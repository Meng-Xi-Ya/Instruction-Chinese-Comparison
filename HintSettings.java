package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class HintSettings {
    public enum Order {
        ENGLISH_FIRST("英文在前"), CHINESE_FIRST("中文在前"), CHINESE_ONLY("只显示中文"), ENGLISH_ONLY("只显示英文");
        public final String label;
        Order(String label) { this.label = label; }
    }

    enum Color {
        VANILLA("默认", 0), WHITE("白色", 0xFFFFFFFF), GRAY("浅灰", 0xFFAAAAAA),
        AQUA("浅青", 0xFF55FFFF), BLUE("浅蓝", 0xFF77AAFF), GREEN("浅绿", 0xFF55FF55),
        YELLOW("黄色", 0xFFFFFF55), GOLD("金色", 0xFFFFAA00), PINK("粉色", 0xFFFF55FF), RED("浅红", 0xFFFF5555);
        final String label;
        final int argb;
        Color(String label, int argb) { this.label = label; this.argb = argb; }
        int apply(int vanilla) { return this == VANILLA ? vanilla : argb; }
    }

    record Style(Color normal, Color selected, boolean italic) {
        int color(int vanilla) {
            return (vanilla == 0xFFFFFF00 ? selected : normal).apply(vanilla);
        }
    }

    private static final Style DEFAULT_STYLE = new Style(Color.VANILLA, Color.VANILLA, false);
    static final HintSettings DEFAULT = new HintSettings(Order.ENGLISH_FIRST, DEFAULT_STYLE, DEFAULT_STYLE);
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zhcommandhints.properties");
    private static HintSettings current = load();
    final Order order;
    final Style english;
    final Style chinese;

    HintSettings(Order order, Style english, Style chinese) {
        this.order = order;
        this.english = english;
        this.chinese = chinese;
    }

    public static HintSettings get() { return current; }
    public static Order order() { return current.order; }

    private static HintSettings load() {
        Properties values = new Properties();
        if (!Files.exists(FILE)) return DEFAULT;
        try (var in = Files.newInputStream(FILE)) {
            values.load(in);
            Style legacy = readStyle(values, "", DEFAULT_STYLE);
            return new HintSettings(read(values, "order", DEFAULT.order),
                    readStyle(values, "english.", legacy), readStyle(values, "chinese.", legacy));
        } catch (IOException | IllegalArgumentException e) {
            return DEFAULT;
        }
    }

    private static Style readStyle(Properties values, String prefix, Style fallback) {
        return new Style(read(values, prefix + "normal", fallback.normal()),
                read(values, prefix + "selected", fallback.selected()),
                Boolean.parseBoolean(values.getProperty(prefix + "italic", Boolean.toString(fallback.italic()))));
    }

    private static void writeStyle(Properties values, String prefix, Style style) {
        values.setProperty(prefix + "normal", style.normal().name());
        values.setProperty(prefix + "selected", style.selected().name());
        values.setProperty(prefix + "italic", Boolean.toString(style.italic()));
    }

    private static <E extends Enum<E>> E read(Properties values, String key, E fallback) {
        try {
            return Enum.valueOf(fallback.getDeclaringClass(), values.getProperty(key, fallback.name()));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    void save() throws IOException {
        Properties values = new Properties();
        values.setProperty("order", order.name());
        writeStyle(values, "english.", english);
        writeStyle(values, "chinese.", chinese);
        Files.createDirectories(FILE.getParent());
        Path temp = Files.createTempFile(FILE.getParent(), "zhcommandhints-", ".tmp");
        try {
            try (var out = Files.newOutputStream(temp)) {
                values.store(out, "Chinese Command Hints");
            }
            Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            current = this;
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
