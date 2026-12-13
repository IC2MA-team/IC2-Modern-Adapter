package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.math.BigDecimal;

/** Limits for data decoders; not a replacement for Minecraft's resource schemas. */
final class ArchiveResourceValidation {
    static final int MAX_IMAGE_DIMENSION = 2048;
    static final int MAX_IMAGE_PIXELS = 262_144;
    static final int MAX_JSON_DEPTH = 32;
    private static final int MAX_JSON_TOKENS = 32_768;
    private static final byte[] PNG_HEADER = {(byte) 137, 80, 78, 71, 13, 10, 26, 10, 0, 0, 0, 13, 73, 72, 68, 82};

    static void validate(String path, byte[] bytes) throws IOException {
        try {
            if (path.endsWith(".png")) {
                validatePng(bytes);
            } else if (path.toLowerCase(Locale.ROOT).endsWith(".ogg")) {
                if (bytes.length < 27 || bytes[0] != 'O' || bytes[1] != 'g' || bytes[2] != 'g' || bytes[3] != 'S'
                        || bytes[4] != 0) throw new IOException("Invalid Ogg header");
            } else {
                String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
                if (path.endsWith(".json") || path.endsWith(".mcmeta")) {
                    // Bound syntax and nesting before Gson/Minecraft build object trees.
                    new JsonSyntax(text).check();
                } else if (text.indexOf('\0') >= 0) {
                    throw new IOException("NUL in text resource");
                }
                // XML is kept as an opaque UTF-8 legacy resource: never parsed here (no XXE).
            }
        } catch (IOException invalid) {
            throw new IOException("Invalid IC2 resource " + path + ": " + invalid.getMessage(), invalid);
        }
    }

    private static void validatePng(byte[] bytes) throws IOException {
        if (bytes.length < 33) throw new IOException("Truncated PNG header");
        for (int i = 0; i < PNG_HEADER.length; i++) {
            if (bytes[i] != PNG_HEADER[i]) throw new IOException("Invalid PNG signature/IHDR");
        }
        ByteBuffer header = ByteBuffer.wrap(bytes);
        int width = header.getInt(16), height = header.getInt(20);
        if (width <= 0 || height <= 0 || width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION
                || (long) width * height > MAX_IMAGE_PIXELS) throw new IOException("PNG dimensions exceed import limits");
        int depth = Byte.toUnsignedInt(bytes[24]), color = Byte.toUnsignedInt(bytes[25]);
        boolean validDepth = switch (color) {
            case 0 -> depth == 1 || depth == 2 || depth == 4 || depth == 8 || depth == 16;
            case 3 -> depth == 1 || depth == 2 || depth == 4 || depth == 8;
            case 2, 4, 6 -> depth == 8 || depth == 16;
            default -> false;
        };
        if (!validDepth || bytes[26] != 0 || bytes[27] != 0 || (bytes[28] != 0 && bytes[28] != 1)) {
            throw new IOException("Unsupported PNG IHDR fields");
        }
        // Bound chunk framing without inflating pixel/profile/text data. The pinned original
        // has a historical ancillary iCCP CRC error; ZIP CRC + SHA-256 provide input integrity.
        boolean imageData = false;
        for (int offset = 33; offset < bytes.length;) {
            if (bytes.length - offset < 12) throw new IOException("Truncated PNG chunk");
            int length = header.getInt(offset);
            if (length < 0 || length > bytes.length - offset - 12) throw new IOException("Invalid PNG chunk length");
            int type = header.getInt(offset + 4);
            if (type == 0x49484452) throw new IOException("Duplicate PNG IHDR");
            if (type == 0x49444154) imageData = true; // IDAT
            offset += 12 + length;
            if (type == 0x49454E44) { // IEND
                if (length != 0 || offset != bytes.length || !imageData) throw new IOException("Invalid PNG end");
                return;
            }
        }
        throw new IOException("Missing PNG IEND");
    }

    /** Materialize a bounded, strict JSON object only for the consumers that need a tree. */
    static Map<?, ?> parseObject(byte[] bytes) throws IOException {
        String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        return (Map<?, ?>) new JsonSyntax(text, true).check();
    }

    /** Strict JSON syntax/complexity check. The normal archive scan does not materialize trees. */
    private static final class JsonSyntax {
        private final String text;
        private int index;
        private int tokens;

        private final boolean materialize;

        JsonSyntax(String text) { this(text, false); }
        JsonSyntax(String text, boolean materialize) { this.text = text; this.materialize = materialize; }

        Object check() throws IOException {
            whitespace();
            if (!at('{')) throw invalid(); // All reference JSON resources have object roots.
            Object result = value(0);
            whitespace();
            if (index != text.length()) throw invalid();
            return result;
        }

        private Object value(int depth) throws IOException {
            if (++tokens > MAX_JSON_TOKENS || depth > MAX_JSON_DEPTH) throw new IOException("JSON complexity limit exceeded");
            whitespace();
            if (take('{')) {
                Map<String, Object> object = materialize ? new LinkedHashMap<>() : null;
                whitespace();
                if (take('}')) return object;
                do {
                    whitespace();
                    if (++tokens > MAX_JSON_TOKENS) throw new IOException("JSON token limit exceeded");
                    String key = string();
                    whitespace();
                    expect(':');
                    Object item = value(depth + 1);
                    if (materialize) {
                        if (object.containsKey(key)) throw new IOException("Duplicate JSON object key");
                        object.put(key, item);
                    }
                    whitespace();
                } while (take(','));
                expect('}');
                return object;
            } else if (take('[')) {
                ArrayList<Object> array = materialize ? new ArrayList<>() : null;
                whitespace();
                if (take(']')) return array;
                do {
                    Object item = value(depth + 1);
                    if (materialize) array.add(item);
                    whitespace();
                } while (take(','));
                expect(']');
                return array;
            } else if (at('"')) {
                return string();
            } else if (at('t')) {
                literal("true");
                return materialize ? Boolean.TRUE : null;
            } else if (at('f')) {
                literal("false");
                return materialize ? Boolean.FALSE : null;
            } else if (at('n')) {
                literal("null");
                return null;
            } else {
                int start = index;
                number();
                if (!materialize) return null;
                if (index - start > 32) throw new IOException("JSON numeric value exceeds conversion limit");
                try { return new BigDecimal(text.substring(start, index)); }
                catch (NumberFormatException invalid) { throw new IOException("Invalid JSON numeric value", invalid); }
            }
        }

        private String string() throws IOException {
            expect('"');
            StringBuilder result = materialize ? new StringBuilder() : null;
            while (index < text.length()) {
                char c = text.charAt(index++);
                if (c == '"') return materialize ? result.toString() : null;
                if (c < 32) throw invalid();
                if (c == '\\') {
                    if (index >= text.length()) throw invalid();
                    char escaped = text.charAt(index++);
                    if (escaped == 'u') {
                        int code = 0;
                        for (int i = 0; i < 4; i++) {
                            if (index >= text.length() || !isHex(text.charAt(index))) throw invalid();
                            code = (code << 4) | Character.digit(text.charAt(index++), 16);
                        }
                        c = (char) code;
                    } else {
                        c = switch (escaped) {
                            case '"', '\\', '/' -> escaped;
                            case 'b' -> '\b';
                            case 'f' -> '\f';
                            case 'n' -> '\n';
                            case 'r' -> '\r';
                            case 't' -> '\t';
                            default -> throw invalid();
                        };
                    }
                }
                if (materialize) result.append(c);
            }
            throw invalid();
        }

        private static boolean isHex(char c) {
            return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
        }

        private void number() throws IOException {
            take('-');
            if (!take('0')) digits();
            if (take('.')) digits();
            if (take('e') || take('E')) {
                if (!take('+')) take('-');
                digits();
            }
        }

        private void digits() throws IOException {
            int start = index;
            while (index < text.length() && text.charAt(index) >= '0' && text.charAt(index) <= '9') index++;
            if (index == start) throw invalid();
        }

        private void literal(String literal) throws IOException {
            if (!text.startsWith(literal, index)) throw invalid();
            index += literal.length();
        }

        private void whitespace() {
            while (index < text.length() && " \t\r\n".indexOf(text.charAt(index)) >= 0) index++;
        }

        private boolean at(char c) { return index < text.length() && text.charAt(index) == c; }
        private boolean take(char c) { if (!at(c)) return false; index++; return true; }
        private void expect(char c) throws IOException { if (!take(c)) throw invalid(); }
        private IOException invalid() { return new IOException("Invalid JSON syntax at character " + index); }
    }

    private ArchiveResourceValidation() {}
}
