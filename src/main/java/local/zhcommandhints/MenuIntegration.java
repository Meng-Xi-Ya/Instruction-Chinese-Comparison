package local.zhcommandhints;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.io.IOException;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public final class MenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsScreen::new;
    }

    private static final class SettingsScreen extends class_437 {
        private static final String TITLE = "指令汉语对照";
        private static final int GAP = 6;
        private final class_437 parent;
        private HintSettings.Order order = HintSettings.get().order;
        private HintSettings.Style english = HintSettings.get().english;
        private HintSettings.Style chinese = HintSettings.get().chinese;
        private HintSettings.Layout layout = HintSettings.get().layout;
        private HintSettings.Rows rows = HintSettings.get().rows;
        private boolean saveFailed;

        SettingsScreen(class_437 parent) {
            super(class_2561.method_43470(TITLE));
            this.parent = parent;
        }

        @Override
        protected void method_25426() {
            int top = top();
            int width = Math.min(254, field_22789 - 12);
            int left = (field_22789 - width) / 2;
            int columnWidth = (width - GAP) / 2;
            button("排列 · " + order.label, left, top, width, button -> {
                order = next(order);
                setCaption(button, "排列 · " + order.label);
            });
            styleButtons(true, left, top + 36, columnWidth);
            styleButtons(false, left + columnWidth + GAP, top + 36, columnWidth);
            button("候选 · " + layout.label, left, top + 139, columnWidth, button -> {
                layout = next(layout);
                setCaption(button, "候选 · " + layout.label);
            });
            button("行数 · " + rows.label, left + columnWidth + GAP, top + 139, columnWidth, button -> {
                rows = next(rows);
                setCaption(button, "行数 · " + rows.label);
            });
            button("自定义指令对照", left, top + 161, columnWidth, button ->
                    field_22787.method_1507(new CustomLabelsScreen(this)));
            button("保存并返回", left + columnWidth + GAP, top + 161, columnWidth, button -> {
                try {
                    settings().save();
                    method_25419();
                } catch (IOException | SecurityException e) {
                    saveFailed = true;
                }
            });
        }

        private void styleButtons(boolean isEnglish, int x, int y, int width) {
            HintSettings.Style style = style(isEnglish);
            button("普通 · " + style.normal().label, x, y, width, button -> {
                HintSettings.Style old = style(isEnglish);
                HintSettings.Color color = next(old.normal());
                updateStyle(isEnglish, new HintSettings.Style(color, old.selected(), old.italic()));
                setCaption(button, "普通 · " + color.label);
            });
            button("选中 · " + style.selected().label, x, y + 22, width, button -> {
                HintSettings.Style old = style(isEnglish);
                HintSettings.Color color = next(old.selected());
                updateStyle(isEnglish, new HintSettings.Style(old.normal(), color, old.italic()));
                setCaption(button, "选中 · " + color.label);
            });
            button(italicCaption(style), x, y + 44, width, button -> {
                HintSettings.Style old = style(isEnglish);
                HintSettings.Style updated = new HintSettings.Style(old.normal(), old.selected(), !old.italic());
                updateStyle(isEnglish, updated);
                setCaption(button, italicCaption(updated));
            });
        }

        private HintSettings.Style style(boolean isEnglish) {
            return isEnglish ? english : chinese;
        }

        private void updateStyle(boolean isEnglish, HintSettings.Style style) {
            if (isEnglish) english = style;
            else chinese = style;
        }

        private HintSettings settings() {
            return new HintSettings(order, english, chinese, layout, rows);
        }

        private int top() {
            return Math.max(14, (field_22790 - 184) / 2);
        }

        private void button(String caption, int x, int y, int width, class_4185.class_4241 action) {
            method_37063(class_4185.method_46430(class_2561.method_43470(caption), action)
                    .method_46434(x, y, width, 20).method_46431());
        }

        private static void setCaption(class_4185 button, String caption) {
            button.method_25355(class_2561.method_43470(caption));
        }

        @Override
        public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
            // Minecraft renders the background before calling this method.
            super.method_25394(context, mouseX, mouseY, delta);
            int top = top();
            int center = field_22789 / 2;
            int offset = (Math.min(254, field_22789 - 12) + GAP) / 4;
            context.method_25300(field_22793, TITLE, center, top - 12, 0xFFFFFFFF);
            context.method_25300(field_22793, "英文", center - offset, top + 25, 0xFFFFFFFF);
            context.method_25300(field_22793, "中文", center + offset, top + 25, 0xFFFFFFFF);
            HintSettings preview = settings();
            context.method_27534(field_22793, CandidateText.create("gamemode", "切换游戏模式", preview, 0xFFAAAAAA),
                    center, top + 105, 0xFFAAAAAA);
            context.method_27534(field_22793, CandidateText.create("time", "时间", preview, 0xFFFFFF00),
                    center, top + 117, 0xFFFFFF00);
            if (saveFailed) context.method_25300(field_22793, "保存失败，请检查配置目录权限", center, top + 128, 0xFFFF7777);
        }

        private static String italicCaption(HintSettings.Style style) {
            return "斜体 · " + (style.italic() ? "开启" : "关闭");
        }

        @Override
        public void method_25419() {
            field_22787.method_1507(parent);
        }

        private static <T extends Enum<T>> T next(T value) {
            T[] choices = value.getDeclaringClass().getEnumConstants();
            return choices[(value.ordinal() + 1) % choices.length];
        }
    }
}
