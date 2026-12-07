package local.zhcommandhints;

import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;

public final class CandidateText {
    private CandidateText() {}

    public static class_5250 create(String original, String label, HintSettings settings, int vanillaColor) {
        if (label == null || settings.order == HintSettings.Order.ENGLISH_ONLY) {
            return segment(original, settings.english, vanillaColor);
        }
        if (settings.order == HintSettings.Order.CHINESE_ONLY) {
            return segment(label, settings.chinese, vanillaColor);
        }
        class_5250 english = segment(original, settings.english, vanillaColor);
        class_5250 chinese = segment(label, settings.chinese, vanillaColor);
        class_5250 first = settings.order == HintSettings.Order.ENGLISH_FIRST ? english : chinese;
        class_5250 second = settings.order == HintSettings.Order.ENGLISH_FIRST ? chinese : english;
        return class_2561.method_43470("").method_10852(first)
                .method_10852(class_2561.method_43470(":")).method_10852(second);
    }

    static class_5250 english(String text, HintSettings settings, int color) {
        return segment(text, settings.english, color);
    }

    static class_5250 chinese(String text, HintSettings settings, int color) {
        return segment(text, settings.chinese, color);
    }

    private static class_5250 segment(String text, HintSettings.Style style, int vanillaColor) {
        return class_2561.method_43470(text).method_10862(class_2583.field_24360
                .method_36139(style.color(vanillaColor) & 0xFFFFFF).method_10982(style.italic()));
    }
}
