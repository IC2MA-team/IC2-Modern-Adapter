import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

/** Local inspection: only names and hashes are emitted, never original text or image bytes. */
public final class ReferenceDataAudit {
    private static String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private static String pixels(InputStream stream) throws Exception {
        try (var in = new MemoryCacheImageInputStream(stream)) {
            var readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) throw new IOException("No image decoder");
            var reader = readers.next();
            try {
                reader.setInput(in, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 2048 || height > 2048 || (long) width * height > 262144) throw new IOException("Image size");
                var image = reader.read(0);
                var md = MessageDigest.getInstance("SHA-256");
                var data = java.nio.ByteBuffer.allocate(8 + 4 * width * height);
                data.putInt(width).putInt(height);
                for (int y=0;y<height;y++) for (int x=0;x<width;x++) data.putInt(image.getRGB(x,y));
                return HexFormat.of().formatHex(md.digest(data.array()));
            } finally { reader.dispose(); }
        }
    }
    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false); // Standalone audit process only.
        try (var zip = new ZipFile(args[0])) {
            for (var entry : Collections.list(zip.entries())) {
                if (entry.isDirectory()) continue;
                String path = entry.getName();
                if (path.endsWith(".png")) {
                    try (var stream = zip.getInputStream(entry)) {
                        System.out.println("P\t" + path + "\t" + pixels(stream));
                    } catch (Exception unsupported) { System.out.println("E\t" + path); }
                } else if (path.startsWith("assets/ic2/lang_ic2/") && path.endsWith(".properties")) {
                    String locale = path.substring(path.lastIndexOf('/') + 1, path.length()-11).toLowerCase(Locale.ROOT);
                    Properties properties = new Properties();
                    try (var reader = new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8)) { properties.load(reader); }
                    for (String key : new TreeSet<>(properties.stringPropertyNames())) {
                        String value = properties.getProperty(key);
                        System.out.println("L\t" + locale + "\t" + hash(value.getBytes(StandardCharsets.UTF_8)));
                    }
                }
            }
        }
        for (int i=1;i<args.length;i++) {
            try (var stream = Files.newInputStream(Path.of(args[i]))) {
                System.out.println("S\t" + (i-1) + "\t" + pixels(stream));
            }
        }
    }
}
