package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

final class CustomLabelsScreen extends class_437 {
    private static final int LIST_TOP = 72;
    private static final int ROW_HEIGHT = 21;
    private final class_437 parent;
    private final CustomLabels labels = CommandLabels.custom();
    private final List<class_4185> rows = new ArrayList<>();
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
        leftWidth = (panelWidth - 12) / 2;
        rightX = leftX + leftWidth + 12;
        rightWidth = panelWidth - leftWidth - 12;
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
        rows.clear();
        int rowCount = Math.max(1, (field_22790 - LIST_TOP - 30) / ROW_HEIGHT);
        for (int i = 0; i < rowCount; i++) {
            int row = i;
            rows.add(button("", leftX, LIST_TOP + i * ROW_HEIGHT, leftWidth, b -> openEditor(entries.get(offset + row))));
        }
        previousButton = button("上一页", leftX, field_22790 - 25, leftHalf, b -> scroll(-rows.size()));
        nextButton = button("下一页", leftX + leftHalf + 4, field_22790 - 25, leftWidth - leftHalf - 4, b -> scroll(rows.size()));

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
        offset = Math.max(0, Math.min(offset, Math.max(0, entries.size() - rows.size())));
        for (int i = 0; i < rows.size(); i++) {
            class_4185 row = rows.get(i);
            int index = offset + i;
            row.field_22764 = index < entries.size();
            if (!row.field_22764) continue;
            Entry entry = entries.get(index);
            String marker = entry.key().equals(selected) ? "▶ " : "";
            String state = entry.custom() ? "自定义" : entry.translation() != null ? "已译" : "未译";
            String title = marker + "[" + state + "] /" + entry.path();
            row.method_25355(class_2561.method_43470(field_22793.method_27523(title, leftWidth - 10)));
        }
        previousButton.field_22763 = offset > 0;
        nextButton.field_22763 = offset + rows.size() < entries.size();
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

    private void openEditor(Entry entry) {
        editing = true;
        selected = entry == null ? null : entry.key();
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
