package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

final class CustomLabelsScreen extends class_437 {
    static final int LIST_TOP = 92;
    static final int ROW_HEIGHT = 18;
    static final int TEXT = 0xFFF3F3F3;
    static final int MUTED = 0xFFD0D6DD;
    static final int TRANSLATED = 0xFF91E9A2;
    static final int UNTRANSLATED = 0xFFFF8F8F;
    private final class_437 parent;
    private final CustomLabels labels = CommandLabels.custom();
    private class_339 rows;
    private int visibleRows;
    private Set<String> gamePaths = Set.of();
    private Map<String, Entry> entries = Map.of();
    private CommandTree.View tree = new CommandTree.View(List.of(), 0, 0);
    private final Set<String> toggled = new HashSet<>();
    private String focusedRow;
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
    private Entry selection;

    String selectionPath() { return selection == null ? null : selection.path(); }
    String focusId() { return focusedRow; }
    int startRow() { return offset; }
    List<CommandTree.Row> treeRows() { return tree.rows(); }
    Entry entryAt(String path) { return entries.get(path); }

    void focus(CommandTree.Row row, int index) {
        focusedRow = row.id();
        if (index < offset) offset = index;
        if (index >= offset + visibleRows) offset = index - visibleRows + 1;
        updateRows();
    }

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
        visibleRows = Math.max(0, (field_22790 - LIST_TOP - 51) / ROW_HEIGHT);
        rows = method_37063(new CommandRows(this, field_22793, leftX, leftWidth, visibleRows).createRows());
        previousButton = button("上一页", leftX, field_22790 - 25, leftHalf, b -> page(-1));
        nextButton = button("下一页", leftX + leftHalf + 4, field_22790 - 25, leftWidth - leftHalf - 4, b -> page(1));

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

    boolean filtering() { return filter != Filter.ALL || !query.isBlank(); }

    private void refreshEntries() {
        Set<String> paths = new TreeSet<>(gamePaths);
        Set<String> keys = new HashSet<>();
        Map<String, Entry> all = new HashMap<>();
        for (String path : paths) {
            Entry e = entry(path);
            keys.add(e.key());
            all.put(path, e);
        }
        for (String path : labels.entries().keySet()) {
            if (keys.add(path)) {
                paths.add(path);
                all.put(path, entry(path));
            }
        }
        entries = all;
        rebuildTree();
    }

    private void rebuildTree() {
        String needle = query.strip().toLowerCase(Locale.ROOT);
        tree = CommandTree.view(entries.keySet(), path -> {
            Entry e = entries.get(path);
            if (filter == Filter.TRANSLATED && e.translation() == null) return false;
            if (filter == Filter.UNTRANSLATED && e.translation() != null) return false;
            if (filter == Filter.CUSTOM && !e.custom()) return false;
            return needle.isEmpty() || ("/" + path).toLowerCase(Locale.ROOT).contains(needle)
                    || CommandTree.source(path).label().toLowerCase(Locale.ROOT).contains(needle)
                    || (e.translation() != null && e.translation().toLowerCase(Locale.ROOT).contains(needle));
        }, filtering(), toggled);
        updateRows();
    }

    private Entry entry(String path) {
        String normalized = CustomLabels.normalize(path.startsWith("/") ? "/" + path : path);
        int start = path.lastIndexOf(' ') + 1;
        String translation = CommandLabels.translation(path.substring(start), start + 1, "/" + path);
        return new Entry(path, normalized, translation, labels.entries().containsKey(normalized));
    }

    private RowPages pagination() {
        return new RowPages(tree.rows().size(), visibleRows);
    }

    private void updateRows() {
        offset = pagination().clamp(offset);
        previousButton.field_22763 = visibleRows > 0 && offset > 0;
        nextButton.field_22763 = visibleRows > 0 && offset + visibleRows < tree.rows().size();
        rows.field_22763 = visibleRows > 0 && !tree.rows().isEmpty();
        int index = visibleSelection();
        rows.method_25355(class_2561.method_43470(index < 0 ? "指令列表" :
                "指令列表：" + tree.rows().get(index).text()));
    }

    int visibleSelection() {
        for (int i = offset; i < Math.min(tree.rows().size(), offset + visibleRows); i++) {
            if (tree.rows().get(i).id().equals(focusedRow)) return i;
        }
        return -1;
    }

    int rowAt(double y) {
        if (y < LIST_TOP || y >= LIST_TOP + visibleRows * ROW_HEIGHT) return -1;
        int index = offset + (int) ((y - LIST_TOP) / ROW_HEIGHT);
        return index < tree.rows().size() ? index : -1;
    }

    private void scroll(int step) {
        offset += step;
        updateRows();
    }

    private void page(int step) {
        if (visibleRows == 0) return;
        offset = pagination().turn(offset, step);
        updateRows();
    }

    @Override
    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        if (x >= leftX && x < leftX + leftWidth && y >= LIST_TOP && y < LIST_TOP + visibleRows * ROW_HEIGHT && vertical != 0) {
            scroll(vertical < 0 ? 1 : -1);
            return true;
        }
        return super.method_25401(x, y, horizontal, vertical);
    }

    int translationX() {
        return leftX + leftWidth * 58 / 100;
    }

    String fit(String text, int width) {
        if (field_22793.method_27523(text, width).equals(text)) return text;
        return field_22793.method_27523(text, Math.max(0, width - 9)) + "…";
    }

    int indent(CommandTree.Row row) {
        return leftX + 5 + Math.min(row.depth() * 10, Math.max(0, translationX() - leftX - 42));
    }

    void activate(CommandTree.Row row, boolean toggle) {
        focusedRow = row.id();
        if ((toggle || row.path() == null) && row.branch()) {
            if (!filtering()) {
                if (!toggled.add(row.id())) toggled.remove(row.id());
                rebuildTree();
            } else updateRows();
        } else if (row.path() != null) openEditor(entries.get(row.path()));
    }

    private void openEditor(Entry entry) {
        editing = true;
        selection = entry;
        if (entry != null) focusedRow = "p:" + entry.path();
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
        command.field_22763 = selection == null;
        deleteButton.field_22763 = selection != null && labels.entries().containsKey(selection.key());
    }

    private void save() throws IOException {
        String path = draftCommand.strip();
        String key = labels.put(selection == null ? null : selection.key(), path, draftChinese);
        refreshEntries();
        openEditor(entry(path.startsWith("/") ? path.substring(1) : key));
        report("对照已保存", false);
    }

    private void remove() throws IOException {
        if (selectionPath() == null) return;
        String path = selectionPath();
        labels.remove("/" + path);
        refreshEntries();
        openEditor(gamePaths.contains(path) ? entry(path) : null);
        report("已删除自定义对照", false);
    }

    private void importFile() throws IOException {
        int count = labels.importFrom(path());
        refreshEntries();
        if (selectionPath() != null) openEditor(entry(selectionPath()));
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
        if (tree.rows().isEmpty()) {
            String message = connected ? "没有匹配的指令" : "进入世界后可查看当前指令";
            graphics.method_25300(field_22793, message, leftCenter, LIST_TOP + 4, 0xFFBBBBBB);
        }
        int pages = pagination().count();
        String page = pages == 0 ? "第 0 / 0 页" : "第 " + (offset / visibleRows + 1) + " / " + pages + " 页 · "
                + (offset + 1) + "–" + Math.min(offset + visibleRows, tree.rows().size()) + " / " + tree.rows().size() + " 行";
        graphics.method_25300(field_22793, fit(page, leftWidth), leftCenter, field_22790 - 47, MUTED);
        graphics.method_25300(field_22793, fit("共 " + tree.total() + " 条 · 命中 " + tree.matches() + " 条", leftWidth),
                leftCenter, field_22790 - 36, MUTED);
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

    record Entry(String path, String key, String translation, boolean custom) {}

    private enum Filter {
        ALL("全部"), TRANSLATED("已译"), UNTRANSLATED("未译"), CUSTOM("自定义");
        private final String label;

        Filter(String label) { this.label = label; }
        Filter next() { return values()[(ordinal() + 1) % values().length]; }
    }

    @FunctionalInterface
    private interface IoAction { void run() throws IOException; }
}
