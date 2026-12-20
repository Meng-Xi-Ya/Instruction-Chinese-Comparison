package local.zhcommandhints;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

final class CommandProfile {
    private static final Properties COMMANDS = new Properties();

    static {
        try (InputStream reader = CommandProfile.class.getResourceAsStream("/zhcommandhints-profile.properties")) {
            if (reader != null) COMMANDS.load(new InputStreamReader(reader, StandardCharsets.UTF_8));
        } catch (IOException | IllegalArgumentException e) {
            System.getLogger("zhcommandhints").log(System.Logger.Level.WARNING, "Could not read command labels", e);
        }
    }

    static String get(String key, String fallback) {
        return COMMANDS.getProperty(key, fallback);
    }
}
