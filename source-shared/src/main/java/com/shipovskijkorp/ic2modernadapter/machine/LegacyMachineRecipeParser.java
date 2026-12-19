package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.recipe.LegacyIniRecipeParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for IC2's standard-machine ini recipe files. */
public final class LegacyMachineRecipeParser {
    private static final Pattern COUNT_SUFFIX = Pattern.compile("^(.*)\\*(\\d+)$");

    public static List<LegacyMachineRecipeDefinition> parse(
            MachineSpec machine,
            String fileName,
            byte[] ini) {
        return parse(machine, fileName, ini, false, false);
    }

    public static List<LegacyMachineRecipeDefinition> parse(
            MachineSpec machine,
            String fileName,
            byte[] ini,
            boolean parseFluidAmount) {
        return parse(machine, fileName, ini, parseFluidAmount, false);
    }

    public static List<LegacyMachineRecipeDefinition> parse(
            MachineSpec machine,
            String fileName,
            byte[] ini,
            boolean parseFluidAmount,
            boolean parseHeat) {
        List<LegacyMachineRecipeDefinition> result = new ArrayList<>();
        int logicalLine = 0;
        for (String rawLine : logicalLines(ini)) {
            logicalLine++;
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            int equals = line.indexOf('=');
            if (equals < 0) {
                throw parseError("Missing '='", logicalLine, rawLine);
            }

            CountedToken input = parseCounted(stripMachineAttributes(line.substring(0, equals)), logicalLine, rawLine);
            String outputText = line.substring(equals + 1).trim();
            List<LegacyMachineRecipeDefinition.Output> outputs = new ArrayList<>();
            int fluidMb = 0;
            int heat = 0;
            int duration = machine.operationTicks();
            for (String rawOutput : splitOutputs(outputText)) {
                String token = rawOutput.trim();
                if (token.isEmpty()) {
                    continue;
                }
                if (machine == MachineSpec.BLAST_FURNACE && token.startsWith("@duration:")) {
                    duration = parseIntAttribute(token, "@duration:", "Invalid duration", logicalLine, rawLine);
                    continue;
                }
                if ((parseFluidAmount || machine == MachineSpec.BLAST_FURNACE) && token.startsWith("@fluid:")) {
                    fluidMb = parseIntAttribute(token, "@fluid:", "Invalid fluid amount", logicalLine, rawLine);
                    continue;
                }
                if (parseHeat && token.startsWith("@heat:")) {
                    heat = parseIntAttribute(token, "@heat:", "Invalid heat amount", logicalLine, rawLine);
                    continue;
                }
                if (isMachineAttribute(token)) {
                    continue;
                }
                CountedToken output = parseCounted(stripMachineAttributes(token), logicalLine, rawLine);
                outputs.add(new LegacyMachineRecipeDefinition.Output(
                        LegacyIniRecipeParser.normalizeOutput(output.token()), output.count()));
            }

            result.add(new LegacyMachineRecipeDefinition(
                    machine,
                    fileName + ":" + logicalLine,
                    LegacyIniRecipeParser.normalizeIngredient(input.token()),
                    input.count(),
                    outputs,
                    fluidMb,
                    heat,
                    duration));
        }
        return List.copyOf(result);
    }

    private static List<String> splitOutputs(String text) {
        String normalized = text.trim().replaceAll(",\\s+", " ");
        if (normalized.isEmpty()) {
            return List.of();
        }
        return List.of(normalized.split("\\s+"));
    }

    private static int parseIntAttribute(String token, String prefix, String error, int lineNumber, String rawLine) {
        try {
            return Integer.parseInt(token.substring(prefix.length()));
        } catch (NumberFormatException e) {
            throw parseError(error, lineNumber, rawLine);
        }
    }

    private static CountedToken parseCounted(String text, int lineNumber, String rawLine) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            throw parseError("Missing machine recipe token", lineNumber, rawLine);
        }
        Matcher count = COUNT_SUFFIX.matcher(trimmed);
        if (count.matches()) {
            return new CountedToken(count.group(1).trim(), Integer.parseInt(count.group(2)));
        }
        return new CountedToken(trimmed, 1);
    }

    /** Machine ini files use attributes like @exact; they constrain old IC2 matching diagnostics only. */
    private static String stripMachineAttributes(String text) {
        List<String> kept = new ArrayList<>();
        for (String part : text.trim().split("\\s+")) {
            if (part.isEmpty() || isMachineAttribute(part)) {
                continue;
            }
            kept.add(part);
        }
        return String.join(" ", kept);
    }


    private static boolean isMachineAttribute(String token) {
        return token.startsWith("@");
    }

    private static List<String> logicalLines(byte[] bytes) {
        String text = new String(bytes, StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n');
        String[] physical = text.split("\n", -1);
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : physical) {
            String trimmed = line.stripTrailing();
            boolean continued = trimmed.endsWith("\\");
            if (continued) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(trimmed);
            if (!continued) {
                result.add(current.toString());
                current.setLength(0);
            }
        }
        if (current.length() > 0) {
            result.add(current.toString());
        }
        return result;
    }

    private static String stripComment(String line) {
        String trimmed = line.stripLeading();
        return trimmed.startsWith(";") ? "" : line;
    }

    private static IllegalArgumentException parseError(String message, int line, String source) {
        return new IllegalArgumentException(message + " at logical line " + line + ": " + source);
    }

    private record CountedToken(String token, int count) {
    }

    private LegacyMachineRecipeParser() {
    }
}
