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

    enum Layout { COMPACT("紧凑"), COLUMNS("双列");
        final String label;
        Layout(String label) { this.label = label; }
    }

    enum Rows { TEN("10 行", 10), FIFTEEN("15 行", 15), TWENTY("20 行", 20), AUTO("自动", Integer.MAX_VALUE);
        final String label;
        final int limit;
        Rows(String label, int limit) { this.label = label; this.limit = limit; }
    }

    enum Color {
        WHITE("白色", 0xFFFFFFFF), GRAY("浅灰", 0xFFAAAAAA),
        AQUA("浅青", 0xFF55FFFF), BLUE("浅蓝", 0xFF77AAFF), GREEN("浅绿", 0xFF55FF55),
        YELLOW("黄色", 0xFFFFFF55), GOLD("金色", 0xFFFFAA00), PINK("粉色", 0xFFFF55FF), RED("浅红", 0xFFFF5555);
        final String label;
        final int argb;
        Color(String label, int argb) { this.label = label; this.argb = argb; }
    }

    record Style(Color normal, Color selected, boolean italic) {
        int color(int vanilla) {
            return (vanilla == 0xFFFFFF00 ? selected : normal).argb;
        }
    }

    static final HintSettings DEFAULT = new HintSettings(Order.ENGLISH_FIRST,
            new Style(Color.AQUA, Color.YELLOW, false), new Style(Color.GREEN, Color.YELLOW, false));
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zhcommandhints.properties");
    private static HintSettings current = load();
    final Order order;
    final Style english;
    final Style chinese;
    final Layout layout;
    final Rows rows;

    HintSettings(Order order, Style english, Style chinese) {
        this(order, english, chinese, Layout.COMPACT, Rows.TEN);
    }

    HintSettings(Order order, Style english, Style chinese, Layout layout, Rows rows) {
        this.order = order;
        this.layout = layout;
        this.rows = rows;
        this.english = english;
        this.chinese = chinese;
    }

    public static HintSettings get() { return current; }
    public static Order order() { return current.order; }

    public boolean twoColumns() {
        return layout == Layout.COLUMNS && (order == Order.ENGLISH_FIRST || order == Order.CHINESE_FIRST);
    }

    public boolean chineseFirst() { return order == Order.CHINESE_FIRST; }

    public int suggestionRows(int screenHeight) {
        return Math.max(1, Math.min(rows.limit, (screenHeight - 17) / 12));
    }

    private static HintSettings load() {
        Properties values = new Properties();
        if (!Files.exists(FILE)) return DEFAULT;
        try (var in = Files.newInputStream(FILE)) {
            values.load(in);
            return new HintSettings(read(values, "order", DEFAULT.order),
                    readStyle(values, "english.", DEFAULT.english),
                    readStyle(values, "chinese.", DEFAULT.chinese),
                    read(values, "layout", DEFAULT.layout), read(values, "rows", DEFAULT.rows));
        } catch (IOException | IllegalArgumentException e) {
            return DEFAULT;
        }
    }

    private static Style readStyle(Properties values, String prefix, Style defaults) {
        return new Style(readColor(values, prefix, "normal", defaults.normal()),
                readColor(values, prefix, "selected", defaults.selected()),
                Boolean.parseBoolean(values.getProperty(prefix + "italic",
                        values.getProperty("italic", Boolean.toString(defaults.italic())))));
    }

    private static Color readColor(Properties values, String prefix, String key, Color defaultColor) {
        Color shared = read(values, key, defaultColor);
        return "VANILLA".equals(values.getProperty(prefix + key))
                ? defaultColor : read(values, prefix + key, shared);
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
        values.setProperty("layout", layout.name());
        values.setProperty("rows", rows.name());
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
