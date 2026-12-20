package local.zhcommandhints;

import com.mojang.brigadier.suggestion.Suggestion;
import java.util.List;
import net.minecraft.class_327;
import net.minecraft.class_332;

public record CandidateLayout(int englishWidth, int chineseWidth) {
    private static final int GAP = 8;

    public interface Owner {
        CandidateLayout zhcommandhints$layout();
        CommandScope zhcommandhints$scope();
    }

    public int width() { return englishWidth + GAP + chineseWidth; }

    public static CandidateLayout measure(class_327 font, List<Suggestion> suggestions, String input, int available) {
        return measure(font, suggestions, input, available, CommandScope.ROOT);
    }

    public static CandidateLayout measure(class_327 font, List<Suggestion> suggestions, String input, int available,
                                          CommandScope scope) {
        if (available <= GAP + 16) return null;
        int english = 0;
        int chinese = 0;
        for (Suggestion candidate : suggestions) {
            String original = candidate.getText();
            String label = CommandLabels.translation(original, candidate.getRange().getStart(), input, scope);
            english = Math.max(english, font.method_1727(original) + 1);
            if (label != null) chinese = Math.max(chinese, font.method_1727(label) + 1);
        }
        if (chinese == 0) return null;
        int budget = available - GAP;
        if (english + chinese <= budget) return new CandidateLayout(english, chinese);
        int left = Math.min(english, budget / 2);
        int right = Math.min(chinese, budget - left);
        left = Math.min(english, budget - right);
        return new CandidateLayout(left, right);
    }

    static String fit(class_327 font, String text, int columnWidth) {
        int max = columnWidth - 1;
        if (font.method_1727(text) <= max) return text;
        String suffix = "…";
        int width = font.method_1727(suffix);
        return width > max ? "" : font.method_27523(text, max - width) + suffix;
    }

    public void draw(class_332 context, class_327 font, String english, String chinese, HintSettings settings,
                     int x, int y, int color) {
        int enX = settings.chineseFirst() ? x + chineseWidth + GAP : x;
        int zhX = settings.chineseFirst() ? x : x + englishWidth + GAP;
        context.method_27535(font, CandidateText.english(fit(font, english, englishWidth), settings, color), enX, y, color);
        if (chinese != null) context.method_27535(font,
                CandidateText.chinese(fit(font, chinese, chineseWidth), settings, color), zhX, y, color);
    }
}
