package net.alex9849.cocktailpi.service.wifi;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Runs NetworkManager's command line client and parses its terse (-t) output. */
@Component
public class Nmcli {
    private static final long TIMEOUT_SECONDS = 90;

    /**
     * @return the standard output
     * @throws NmcliException if nmcli is missing, fails or doesn't finish in time
     */
    public String run(String... args) {
        List<String> command = new ArrayList<>();
        command.add("nmcli");
        command.addAll(Arrays.asList(args));
        try {
            Process process = new ProcessBuilder(command).start();
            // nmcli writes little output: reading after waitFor can't block on a full pipe
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new NmcliException("nmcli " + args[0] + " timed out");
            }
            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String err = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (process.exitValue() != 0) {
                throw new NmcliException(err.isEmpty() ? "nmcli failed with exit code " + process.exitValue() : err);
            }
            return out;
        } catch (IOException e) {
            throw new NmcliException("nmcli not available: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NmcliException("interrupted");
        }
    }

    /** Splits a line of tabular terse output: fields are separated by ':', a ':' or '\' in a value is escaped by '\'. */
    static List<String> splitTerse(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                field.append(line.charAt(++i));
            } else if (c == ':') {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        fields.add(field.toString());
        return fields;
    }

    /** @return the non-empty lines of tabular terse output, split into fields */
    static List<List<String>> parseTable(String output) {
        return output.lines().filter(l -> !l.isBlank()).map(Nmcli::splitTerse).toList();
    }

    /**
     * Parses the terse output of a "show" command ("KEY:value" lines, values unescaped). Several objects (e.g. devices)
     * are separated by empty lines. Indexed keys like "IP4.ADDRESS[1]" are stored without the index (first one wins).
     */
    static List<Map<String, String>> parseSections(String output) {
        List<Map<String, String>> sections = new ArrayList<>();
        for (String block : output.split("\n\\s*\n")) {
            Map<String, String> section = new LinkedHashMap<>();
            block.lines().filter(l -> l.contains(":")).forEach(l -> section.putIfAbsent(
                    l.substring(0, l.indexOf(':')).replaceAll("\\[\\d+]$", ""), l.substring(l.indexOf(':') + 1)));
            if (!section.isEmpty()) {
                sections.add(section);
            }
        }
        return sections;
    }

    public static class NmcliException extends IllegalStateException {
        public NmcliException(String message) {
            super(message);
        }
    }
}
