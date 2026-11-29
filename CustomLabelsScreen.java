package local.zhcommandhints;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

final class CustomLabelsScreen extends class_437 {
    private final class_437 parent;
    private final CustomLabels labels = CommandLabels.custom();
    private class_342 command;
    private class_342 chinese;
    private class_342 file;
    private String selected;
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
        int panelWidth = Math.min(360, field_22789 - 12);
        int x = (field_22789 - panelWidth) / 2;
        int y = top();
        int third = (panelWidth - 8) / 3;
        command = text("指令候选路径", x, y + 13, panelWidth, CustomLabels.PATH_LIMIT + 1, draftCommand);
        command.method_1863(value -> draftCommand = value);
        chinese = text("中文对照", x, y + 46, panelWidth, CustomLabels.LABEL_LIMIT, draftChinese);
        chinese.method_1863(value -> draftChinese = value);
        button("上一条", x, y + 70, third, b -> browse(-1));
        button("下一条", x + third + 4, y + 70, third, b -> browse(1));
        button("新建", x + 2 * (third + 4), y + 70, third, b -> select(null));
        button("保存对照", x, y + 93, third, b -> run(this::save));
        button("删除选中", x + third + 4, y + 93, third, b -> run(this::remove));
        button("返回", x + 2 * (third + 4), y + 93, third, b -> method_25419());
        file = text("导入导出文件路径", x, y + 129, panelWidth, 1024, fileName);
        file.method_1863(value -> fileName = value);
        int half = (panelWidth - 4) / 2;
        button("导入并合并", x, y + 153, half, b -> run(this::importFile));
        button("导出文件", x + half + 4, y + 153, panelWidth - half - 4, b -> run(this::exportFile));
    }

    private class_342 text(String label, int x, int y, int width, int max, String value) {
        class_342 widget = new class_342(field_22793, x, y, width, 18, class_2561.method_43470(label));
        widget.method_1880(max);
        widget.method_1852(value);
        return method_37063(widget);
    }

    private void button(String text, int x, int y, int width, class_4185.class_4241 action) {
        method_37063(class_4185.method_46430(class_2561.method_43470(text), action)
                .method_46434(x, y, width, 20).method_46431());
    }

    private void browse(int step) {
        List<String> keys = List.copyOf(labels.entries().keySet());
        if (keys.isEmpty()) {
            report("还没有保存的对照", false);
            return;
        }
        int index = keys.indexOf(selected == null ? "" : selected);
        int next = index < 0 ? (step > 0 ? 0 : keys.size() - 1) : Math.floorMod(index + step, keys.size());
        select(keys.get(next));
        report("第 " + (next + 1) + " / " + keys.size() + " 条", false);
    }

    private void select(String key) {
        selected = key;
        command.method_1852(key == null ? "" : "/" + key);
        chinese.method_1852(key == null ? "" : labels.entries().get(key));
        if (key == null) report("新建对照", false);
    }

    private void save() throws IOException {
        String key = labels.put(selected, draftCommand, draftChinese);
        select(key);
        report("对照已保存 · 共 " + labels.entries().size() + " 条", false);
    }

    private void remove() throws IOException {
        if (selected == null) throw new IllegalArgumentException("请先用上一条或下一条选中对照");
        labels.remove(selected);
        select(null);
        report("已删除选中的对照", false);
    }

    private void importFile() throws IOException {
        int count = labels.importFrom(path());
        if (selected != null) select(selected);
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

    private int top() { return Math.max(14, (field_22790 - 187) / 2); }

    @Override
    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        super.method_25394(graphics, mouseX, mouseY, delta);
        int center = field_22789 / 2;
        int y = top();
        graphics.method_25300(field_22793, "自定义指令对照", center, y - 13, 0xFFFFFFFF);
        graphics.method_25300(field_22793, "候选路径（如 /gamemode creative）", center, y + 2, 0xFFFFFFFF);
        graphics.method_25300(field_22793, "中文对照", center, y + 35, 0xFFFFFFFF);
        graphics.method_25300(field_22793, "TSV 文件路径（相对路径位于 config）", center, y + 118, 0xFFFFFFFF);
        graphics.method_25300(field_22793, field_22793.method_27523(status, field_22789 - 12), center,
                y + 177, error ? 0xFFFF7777 : 0xFFAAFFAA);
    }

    @Override
    public void method_25419() { field_22787.method_1507(parent); }

    @FunctionalInterface
    private interface IoAction { void run() throws IOException; }
}
