package local.zhcommandhints;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ProfileLabels {
    private static final Properties COMMANDS = new Properties();

    static {
        try (Reader reader = open("/zhcommandhints-profile.properties")) {
            if (reader != null) COMMANDS.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            System.getLogger("zhcommandhints").log(System.Logger.Level.WARNING, "Could not read command labels", e);
        }
    }

    private ProfileLabels() {}

    static String get(String path, String key) {
        return COMMANDS.getProperty(path + "/" + key);
    }

    static String carpetRule(String key) {
        return CarpetRules.NAMES.get(key);
    }

    private static Reader open(String resource) {
        InputStream stream = ProfileLabels.class.getResourceAsStream(resource);
        return stream == null ? null : new InputStreamReader(stream, StandardCharsets.UTF_8);
    }

    private static final class CarpetRules {
        private static final Pattern AMS_RULE = Pattern.compile("^ {6}([A-Za-z][A-Za-z0-9_]*): *$");
        private static final Map<String, String> NAMES = load();

        private static Map<String, String> load() {
            Map<String, String> labels = new HashMap<>();
            loadJson(labels, "/assets/carpet/lang/zh_cn.json", "carpet.rule.");
            loadJson(labels, "/assets/carpettisaddition/lang/zh_cn.json", "carpettisaddition.carpet_translations.rule.");
            loadAms(labels);
            return Map.copyOf(labels);
        }

        private static void loadJson(Map<String, String> labels, String resource, String prefix) {
            try (Reader reader = open(resource)) {
                if (reader == null) return;
                for (Map.Entry<String, JsonElement> entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                    String key = entry.getKey();
                    JsonElement value = entry.getValue();
                    if (!key.startsWith(prefix) || !key.endsWith(".name") || !value.isJsonPrimitive()) continue;
                    String rule = key.substring(prefix.length(), key.length() - ".name".length());
                    add(labels, rule, value.getAsString());
                }
            } catch (IOException | RuntimeException e) {
                System.getLogger("zhcommandhints").log(System.Logger.Level.WARNING, "Could not read " + resource, e);
            }
        }

        private static void loadAms(Map<String, String> labels) {
            String resource = "/assets/carpetamsaddition/lang/zh_cn.yml";
            try (Reader reader = open(resource)) {
                if (reader == null) return;
                BufferedReader lines = new BufferedReader(reader);
                boolean translations = false;
                boolean rules = false;
                String rule = null;
                for (String line; (line = lines.readLine()) != null;) {
                    if (line.isBlank() || line.stripLeading().startsWith("#")) continue;
                    if (!line.startsWith("   ")) {
                        translations = line.stripTrailing().equals("  carpet_translations:");
                        rules = false;
                    } else if (translations && !line.startsWith("     ")) {
                        rules = line.stripTrailing().equals("    rule:");
                        rule = null;
                    } else if (rules && !line.startsWith("       ")) {
                        Matcher match = AMS_RULE.matcher(line);
                        rule = match.matches() ? match.group(1) : null;
                    } else if (rules && rule != null && line.startsWith("        name: ")) {
                        String name = line.substring("        name: ".length()).strip();
                        if (name.startsWith("'") && name.endsWith("'") && name.length() > 1) {
                            name = name.substring(1, name.length() - 1).replace("''", "'");
                        } else if (name.startsWith("\"") && name.endsWith("\"") && name.length() > 1) {
                            name = name.substring(1, name.length() - 1);
                        }
                        add(labels, rule, name);
                    }
                }
            } catch (IOException e) {
                System.getLogger("zhcommandhints").log(System.Logger.Level.WARNING, "Could not read " + resource, e);
            }
        }

        private static void add(Map<String, String> labels, String rule, String label) {
            if (!rule.isEmpty() && rule.indexOf('.') < 0 && !label.isBlank()) {
                labels.putIfAbsent(rule.toLowerCase(Locale.ROOT), label);
            }
        }
    }
}
