package local.zhcommandhints;

import java.io.*;
import java.util.ArrayList;
import java.util.function.BiConsumer;

/** Reads the single-line names in the AMS translation mapping. */
final class AmsNames {
    private record Level(int indent, String key) {}

    static void read(Reader source, BiConsumer<String, String> add) throws IOException {
        var lines = new BufferedReader(source);
        var parents = new ArrayList<Level>();
        for (String line; (line = lines.readLine()) != null;) {
            String text = line.stripLeading();
            if (text.isEmpty() || text.startsWith("#")) continue;
            int indent = line.length() - text.length();
            while (!parents.isEmpty() && parents.getLast().indent() >= indent) parents.removeLast();
            int colon = text.indexOf(':');
            if (colon < 1) continue;
            String key = text.substring(0, colon).strip();
            String value = text.substring(colon + 1).strip();
            if (value.isEmpty() || value.startsWith("#")) {
                parents.add(new Level(indent, key));
                continue;
            }
            int n = parents.size();
            if (!key.equals("name") || n < 3 || !parents.get(n - 3).key().equals("carpet_translations")
                    || !parents.get(n - 2).key().equals("rule")) continue;
            String rule = parents.getLast().key();
            if (!rule.matches("[A-Za-z][A-Za-z0-9_]*")) continue;
            char quote = value.charAt(0);
            if (quote == '\'' || quote == '"') {
                value = quoted(value, quote);
            } else {
                value = value.replaceFirst("\\s+#.*$", "");
                if (value.startsWith("|") || value.startsWith(">")) continue;
            }
            if (!value.isBlank()) add.accept(rule, value);
        }
    }

    private static String quoted(String value, char quote) {
        StringBuilder text = new StringBuilder();
        for (int i = 1; i < value.length(); i++) {
            char c = value.charAt(i);
            if (quote == '"' && c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                if (next != '"' && next != '\\') text.append('\\');
                text.append(next);
            } else if (c != quote) {
                text.append(c);
            } else if (quote == '\'' && i + 1 < value.length() && value.charAt(i + 1) == quote) {
                text.append(quote);
                i++;
            } else {
                String tail = value.substring(i + 1).stripLeading();
                return tail.isEmpty() || tail.startsWith("#") ? text.toString() : "";
            }
        }
        return "";
    }
}
