package local.zhcommandhints;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_6382;
import net.minecraft.class_327;
import local.zhcommandhints.CustomLabelsScreen.Entry;
import static local.zhcommandhints.CustomLabelsScreen.*;

final class CommandRows {
    private final CustomLabelsScreen screen;
    private final class_327 rowFont;
    private final int leftX, leftWidth, visibleRows;

    CommandRows(CustomLabelsScreen screen, class_327 font, int leftX, int leftWidth, int visibleRows) {
        this.screen = screen;
        this.rowFont = font;
        this.leftX = leftX;
        this.leftWidth = leftWidth;
        this.visibleRows = visibleRows;
    }

    private static String translationText(Entry entry) {
        return entry.translation() == null ? "[未翻译]" : entry.translation();
    }

    class_339 createRows() {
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
            int hovered = mouseX >= leftX && mouseX < leftX + leftWidth ? screen.rowAt(mouseY) : -1;
            int translationX = screen.translationX();
            int count = Math.min(screen.treeRows().size(), screen.startRow() + visibleRows);
            for (int i = screen.startRow(); i < count; i++) {
                CommandTree.Row row = screen.treeRows().get(i);
                Entry entry = row.path() == null ? null : screen.entryAt(row.path());
                int top = LIST_TOP + (i - screen.startRow()) * ROW_HEIGHT;
                boolean selected = row.id().equals(screen.focusId()) || (entry != null && entry.path().equals(screen.selectionPath()));
                if (selected || i == hovered) {
                    graphics.method_25294(leftX, top, leftX + leftWidth, top + ROW_HEIGHT,
                            selected ? 0x554C88A4 : 0x26FFFFFF);
                }
                if (selected) graphics.method_25294(leftX, top + 2, leftX + 2, top + ROW_HEIGHT - 2, 0xFF8DCAE3);
                int x = screen.indent(row);
                if (row.branch()) graphics.method_25303(rowFont, row.expanded() ? "▾" : "▸", x, top + 5, MUTED);
                graphics.method_25303(rowFont, screen.fit(row.text(), translationX - x - 16), x + 12, top + 5,
                        row.group() ? 0xFF9DE5F6 : TEXT);
                String label = entry == null ? row.descendants() + (row.group() ? " 条" : " 个下级")
                        : translationText(entry);
                graphics.method_25303(rowFont, screen.fit(label, leftX + leftWidth - translationX - 5),
                        translationX, top + 5, entry == null ? MUTED : entry.translation() == null ? UNTRANSLATED : TRANSLATED);
            }
        }

        @Override
        protected void method_47399(class_6382 output) {
            method_37021(output);
        }

        final void clickRow(double x, double y) {
            if (x < leftX || x >= leftX + leftWidth) return;
            int index = screen.rowAt(y);
            if (index < 0) return;
            CommandTree.Row row = screen.treeRows().get(index);
            screen.activate(row, x < screen.indent(row) + 12 && row.branch());
        }

        final boolean expandFocused(boolean expand) {
            int index = screen.visibleSelection();
            if (index < 0 || screen.filtering() || !method_25370()) return false;
            CommandTree.Row row = screen.treeRows().get(index);
            if (!row.branch()) return false;
            if (row.expanded() != expand) screen.activate(row, true);
            return true;
        }

        final boolean navigate(int direction, boolean activate) {
            if (!method_25370() || visibleRows == 0 || screen.treeRows().isEmpty()) return false;
            int current = screen.visibleSelection();
            int index = current < 0 ? screen.startRow() : Math.max(0, Math.min(screen.treeRows().size() - 1, current + direction));
            CommandTree.Row row = screen.treeRows().get(index);
            if (activate) screen.activate(row, false);
            else {
                screen.focus(row, index);
            }
            return true;
        }
    }

    // LEGACY_INPUT
    private final class LegacyRows extends Rows {
        public void method_25348(double x, double y) {
            clickRow(x, y);
        }

        public boolean method_25404(int key, int scan, int modifiers) {
            return switch (key) {
                case 265 -> navigate(-1, false);
                case 264 -> navigate(1, false);
                case 263 -> expandFocused(false);
                case 262 -> expandFocused(true);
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
            clickRow(click.comp_4798(), click.comp_4799());
        }

        @Override
        public boolean method_25404(class_11908 key) {
            if (key.method_74234()) return navigate(-1, false);
            if (key.method_74235()) return navigate(1, false);
            if (key.method_74232()) return expandFocused(false);
            if (key.method_74233()) return expandFocused(true);
            return key.method_74229() && navigate(0, true);
        }
    }
    // EVENT_INPUT_END

}
