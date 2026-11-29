package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_6382;

final class CustomLabelsScreen extends class_437 {
    private static final int LIST_TOP = 92;
    private static final int ROW_HEIGHT = 18;
    private static final int TEXT = 0xFFF3F3F3;
    private static final int MUTED = 0xFFD0D6DD;
    private static final int TRANSLATED = 0xFF91E9A2;
    private static final int UNTRANSLATED = 0xFFFF8F8F;
    private final class_437 parent;
    private final CustomLabels labels = CommandLabels.custom();
    private Rows rows;
    private int visibleRows;
    private Set<String> gamePaths = Set.of();
    private List<Entry> entries = List.of();
    private Filter filter = Filter.ALL;
    private class_342 command;
    private class_342 chinese;
    private class_4185 saveButton;
    private class_4185 deleteButton;
    private class_4185 previousButton;
    private class_4185 nextButton;
    private boolean connected;
    private boolean editing;
    private int offset;
    private int leftX;
    private int leftWidth;
    private int rightX;
    private int rightWidth;
    private String selected;
    private String selectedPath;
    private String query = "";
    private String draftCommand = "";
    private String draftChinese = "";
    private String fileName = "zhcommandhints-export.tsv";
    private String status = "";
    private boolean error;

    CustomLabelsScreen(class_437 parent) {
        super(class_2561.method_43470("自定义指令对照"));
        this.parent = parent;
        if (labels.loadFailed()) report("自定义配置无法读取，请检查 config 中的 TSV 文件", true);
    }

    @Override
    protected void method_25426() {
        int panelWidth = Math.min(660, field_22789 - 16);
        leftX = (field_22789 - panelWidth) / 2;
        leftWidth = (panelWidth - 14) * 55 / 100;
        rightX = leftX + leftWidth + 14;
        rightWidth = panelWidth - leftWidth - 14;
        int leftHalf = (leftWidth - 4) / 2;
        int rightHalf = (rightWidth - 4) / 2;
        var connection = field_22787.method_1562();
        connected = connection != null;
        gamePaths = connected ? CommandCatalog.paths(connection.method_2886().getRoot()) : Set.of();
        text("搜索指令或中文", leftX, 25, leftWidth, 256, query).method_1863(value -> {
            query = value;
            offset = 0;
            refreshEntries();
        });
        button("筛选 · " + filter.label, leftX, 47, leftHalf, b -> {
            filter = filter.next();
            b.method_25355(class_2561.method_43470("筛选 · " + filter.label));
            offset = 0;
            refreshEntries();
        });
        button("手动新增", leftX + leftHalf + 4, 47, leftWidth - leftHalf - 4, b -> openEditor(null));
        visibleRows = Math.max(0, (field_22790 - LIST_TOP - 30) / ROW_HEIGHT);
        rows = method_37063(createRows());
        previousButton = button("上一页", leftX, field_22790 - 25, leftHalf, b -> scroll(-visibleRows));
        nextButton = button("下一页", leftX + leftHalf + 4, field_22790 - 25, leftWidth - leftHalf - 4, b -> scroll(visibleRows));

        command = text("指令候选路径", rightX, 37, rightWidth, CustomLabels.PATH_LIMIT + 1, draftCommand);
        command.method_1863(value -> draftCommand = value);
        chinese = text("中文对照", rightX, 70, rightWidth, CustomLabels.LABEL_LIMIT, draftChinese);
        chinese.method_1863(value -> draftChinese = value);
        saveButton = button("保存对照", rightX, 92, rightHalf, b -> run(this::save));
        deleteButton = button("删除自定义", rightX + rightHalf + 4, 92, rightWidth - rightHalf - 4, b -> run(this::remove));

        text("导入导出文件路径", rightX, 128, rightWidth, 1024, fileName).method_1863(value -> fileName = value);
        button("导入并合并", rightX, 150, rightHalf, b -> run(this::importFile));
        button("导出文件", rightX + rightHalf + 4, 150, rightWidth - rightHalf - 4, b -> run(this::exportFile));
        button("返回", rightX, field_22790 - 25, rightWidth, b -> method_25419());
        refreshEntries();
        updateEditor();
    }

    private class_342 text(String label, int x, int y, int width, int max, String value) {
        class_342 widget = new class_342(field_22793, x, y, width, 18, class_2561.method_43470(label));
        widget.method_1880(max);
        widget.method_1852(value);
        return method_37063(widget);
    }

    private class_4185 button(String title, int x, int y, int width, class_4185.class_4241 action) {
        return method_37063(class_4185.method_46430(class_2561.method_43470(title), action)
                .method_46434(x, y, width, 20).method_46431());
    }

    private void refreshEntries() {
        List<Entry> found = new ArrayList<>();
        String needle = query.strip().toLowerCase(Locale.ROOT);
        Set<String> paths = (filter == Filter.CUSTOM || !connected) ? labels.entries().keySet() : gamePaths;
        for (String path : paths) {
            Entry entry = entry(path);
            if (filter == Filter.TRANSLATED && entry.translation() == null) continue;
            if (filter == Filter.UNTRANSLATED && entry.translation() != null) continue;
            if (needle.isEmpty() || ("/" + path).toLowerCase(Locale.ROOT).contains(needle)
                    || (entry.translation() != null && entry.translation().toLowerCase(Locale.ROOT).contains(needle))) {
                found.add(entry);
            }
        }
        entries = found;
        updateRows();
    }

    private Entry entry(String path) {
        String normalized = CustomLabels.normalize(path.startsWith("/") ? "/" + path : path);
        int start = path.lastIndexOf(' ') + 1;
        String translation = CommandLabels.translation(path.substring(start), start + 1, "/" + path);
        return new Entry(path, normalized, translation, labels.entries().containsKey(normalized));
    }

    private void updateRows() {
        offset = Math.max(0, Math.min(offset, Math.max(0, entries.size() - visibleRows)));
        previousButton.field_22763 = visibleRows > 0 && offset > 0;
        nextButton.field_22763 = visibleRows > 0 && offset + visibleRows < entries.size();
        int count = Math.min(visibleRows, entries.size() - offset);
        rows.field_22763 = count > 0;
        int index = visibleSelection();
        rows.method_25355(class_2561.method_43470(index < 0 ? "指令列表" :
                "指令列表：/" + entries.get(index).path() + "，" + translationText(entries.get(index))));
    }

    private int visibleSelection() {
        for (int i = offset; i < Math.min(entries.size(), offset + visibleRows); i++) {
            if (entries.get(i).path().equals(selectedPath)) return i;
        }
        return -1;
    }

    private int rowAt(double y) {
        if (y < LIST_TOP || y >= LIST_TOP + visibleRows * ROW_HEIGHT) return -1;
        int index = offset + (int) ((y - LIST_TOP) / ROW_HEIGHT);
        return index < entries.size() ? index : -1;
    }

    private static String translationText(Entry entry) {
        return entry.translation() == null ? "[未翻译]" : entry.translation();
    }

    private void scroll(int step) {
        offset += step;
        updateRows();
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        if (x >= leftX && x < leftX + leftWidth && y >= LIST_TOP && y < field_22790 - 25 && vertical != 0) {
            scroll(vertical < 0 ? 1 : -1);
            return true;
        }
        return super.method_25401(x, y, horizontal, vertical);
    }

    private int translationX() {
        return leftX + leftWidth * 58 / 100;
    }

    private String fit(String text, int width) {
        if (field_22793.method_27523(text, width).equals(text)) return text;
        return field_22793.method_27523(text, width - 9) + "…";
    }

    private Rows createRows() {
        // INPUT_FACTORY
        String mouseEvent = FabricLoader.getInstance().getMappingResolver()
                .mapClassName("intermediary", "net.minecraft.class_11909");
        try {
            Class.forName(mouseEvent, false, getClass().getClassLoader());
            return new EventRows();
        } catch (ClassNotFoundException ignored) {
            return new LegacyRows();
        }
        // INPUT_FACTORY_END
    }

    private abstract class Rows extends class_339 {
        Rows() {
            super(leftX, LIST_TOP, leftWidth, visibleRows * ROW_HEIGHT, class_2561.method_43470("指令列表"));
        }

        @Override
        protected void method_48579(class_332 graphics, int mouseX, int mouseY, float delta) {
            int hovered = mouseX >= leftX && mouseX < leftX + leftWidth ? rowAt(mouseY) : -1;
            int translationX = translationX();
            int count = Math.min(entries.size(), offset + visibleRows);
            for (int i = offset; i < count; i++) {
                Entry entry = entries.get(i);
                int top = LIST_TOP + (i - offset) * ROW_HEIGHT;
                boolean selected = entry.path().equals(selectedPath);
                if (selected || i == hovered) {
                    graphics.method_25294(leftX, top, leftX + leftWidth, top + ROW_HEIGHT,
                            selected ? 0x554C88A4 : 0x26FFFFFF);
                }
                if (selected) {
                    graphics.method_25294(leftX, top + 2, leftX + 2, top + ROW_HEIGHT - 2, 0xFF8DCAE3);
                }
                graphics.method_25303(field_22793, fit("/" + entry.path(), translationX - leftX - 13),
                        leftX + 7, top + 5, TEXT);
                graphics.method_25303(field_22793, fit(translationText(entry), leftX + leftWidth - translationX - 5),
                        translationX, top + 5, entry.translation() == null ? UNTRANSLATED : TRANSLATED);
            }
        }

        @Override
        protected void method_47399(class_6382 output) {
            method_37021(output);
        }

        final void clickRow(double y) {
            int index = rowAt(y);
            if (index >= 0) openEditor(entries.get(index));
        }

        final boolean navigate(int direction, boolean activate) {
            if (!method_25370() || visibleRows == 0 || entries.isEmpty()) return false;
            int current = visibleSelection();
            if (activate) {
                openEditor(entries.get(current < 0 ? offset : current));
            } else {
                int index = current < 0 ? offset : Math.max(0, Math.min(entries.size() - 1, current + direction));
                if (index < offset) offset = index;
                if (index >= offset + visibleRows) offset = index - visibleRows + 1;
                openEditor(entries.get(index));
            }
            return true;
        }
    }

    // LEGACY_INPUT
    private final class LegacyRows extends Rows {
        public void method_25348(double x, double y) {
            clickRow(y);
        }

        public boolean method_25404(int key, int scan, int modifiers) {
            return switch (key) {
                case 265 -> navigate(-1, false);
                case 264 -> navigate(1, false);
                case 257, 335, 32 -> navigate(0, true);
                default -> false;
            };
        }
    }
    // LEGACY_INPUT_END

    // EVENT_INPUT
    private final class EventRows extends Rows {
        @Override
        public void method_25348(class_11909 click, boolean doubleClick) {
            clickRow(click.comp_4799());
        }

        @Override
        public boolean method_25404(class_11908 key) {
            if (key.method_74234()) return navigate(-1, false);
            if (key.method_74235()) return navigate(1, false);
            return key.method_74229() && navigate(0, true);
        }
    }
    // EVENT_INPUT_END

    private void openEditor(Entry entry) {
        editing = true;
        selected = entry == null ? null : entry.key();
        selectedPath = entry == null ? null : entry.path();
        command.method_1852(entry == null ? "" : "/" + entry.path());
        chinese.method_1852(entry == null || entry.translation() == null ? "" : entry.translation());
        report("", false);
        updateEditor();
        updateRows();
    }

    private void updateEditor() {
        command.field_22764 = editing;
        chinese.field_22764 = editing;
        saveButton.field_22764 = editing;
        deleteButton.field_22764 = editing;
        command.field_22763 = selected == null;
        deleteButton.field_22763 = selected != null && labels.entries().containsKey(selected);
    }

    private void save() throws IOException {
        String path = draftCommand.strip();
        String key = labels.put(selected, path, draftChinese);
        refreshEntries();
        openEditor(entry(path.startsWith("/") ? path.substring(1) : key));
        report("对照已保存", false);
    }

    private void remove() throws IOException {
        if (selected == null) return;
        String path = draftCommand.substring(1);
        labels.remove(draftCommand);
        refreshEntries();
        openEditor(gamePaths.contains(path) ? entry(path) : null);
        report("已删除自定义对照", false);
    }

    private void importFile() throws IOException {
        int count = labels.importFrom(path());
        refreshEntries();
        if (selected != null) openEditor(entry(draftCommand.substring(1)));
        report("已导入 " + count + " 条 · 同名路径已更新", false);
    }

    private void exportFile() throws IOException {
        labels.exportTo(path());
        report("已导出 " + labels.entries().size() + " 条", false);
    }

    private Path path() {
        if (fileName.isBlank()) throw new IllegalArgumentException("请输入文件路径");
        Path path = Path.of(fileName.strip());
        return path.isAbsolute() ? path : FabricLoader.getInstance().getConfigDir().resolve(path);
    }

    private void run(IoAction action) {
        try { action.run(); }
        catch (FileAlreadyExistsException e) { report("文件已存在，请换一个导出文件名", true); }
        catch (IOException | IllegalArgumentException | SecurityException e) {
            report(e.getMessage() == null ? "文件操作失败" : e.getMessage(), true);
        }
    }

    private void report(String message, boolean failed) {
        status = message;
        error = failed;
    }

    @Override
    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        super.method_25394(graphics, mouseX, mouseY, delta);
        graphics.method_25300(field_22793, "自定义指令对照", field_22789 / 2, 9, 0xFFFFFFFF);
        graphics.method_25303(field_22793, "指令", leftX + 7, 76, MUTED);
        graphics.method_25303(field_22793, "中文对照", translationX(), 76, MUTED);
        graphics.method_25294(leftX, 87, leftX + leftWidth, 88, 0x40FFFFFF);
        int leftCenter = leftX + leftWidth / 2;
        int rightCenter = rightX + rightWidth / 2;
        if (entries.isEmpty()) {
            String message = connected ? "没有匹配的指令" : "进入世界后可查看当前指令";
            graphics.method_25300(field_22793, message, leftCenter, LIST_TOP + 4, 0xFFBBBBBB);
        }
        if (editing) {
            graphics.method_25300(field_22793, "指令候选路径", rightCenter, 25, 0xFFFFFFFF);
            graphics.method_25300(field_22793, "中文对照", rightCenter, 58, 0xFFFFFFFF);
        } else {
            graphics.method_25300(field_22793, "在左侧选择要编辑的指令", rightCenter, 56, 0xFFBBBBBB);
        }
        graphics.method_25300(field_22793, "TSV 文件路径", rightCenter, 116, 0xFFFFFFFF);
        graphics.method_25300(field_22793, field_22793.method_27523(status, rightWidth), rightCenter,
                175, error ? 0xFFFF7777 : 0xFFAAFFAA);
    }

    @Override
    public void method_25419() { field_22787.method_1507(parent); }

    private record Entry(String path, String key, String translation, boolean custom) {}

    private enum Filter {
        ALL("全部"), TRANSLATED("已译"), UNTRANSLATED("未译"), CUSTOM("自定义");
        private final String label;

        Filter(String label) { this.label = label; }
        Filter next() { return values()[(ordinal() + 1) % values().length]; }
    }

    @FunctionalInterface
    private interface IoAction { void run() throws IOException; }
}
