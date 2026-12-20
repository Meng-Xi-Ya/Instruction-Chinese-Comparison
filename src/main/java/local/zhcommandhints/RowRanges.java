package local.zhcommandhints;

import com.mojang.brigadier.suggestion.Suggestion;
import java.util.IdentityHashMap;

/** Per-popup render strings. Identical spellings may replace different parts of the input. */
public final class RowRanges {
    private final IdentityHashMap<Suggestion, String> texts = new IdentityHashMap<>();
    private final IdentityHashMap<String, Integer> starts = new IdentityHashMap<>();

    public String text(Suggestion suggestion) {
        String text = texts.get(suggestion);
        if (text == null) {
            text = suggestion.getText();
            if (starts.containsKey(text)) text = new String(text);
            starts.put(text, suggestion.getRange().getStart());
            texts.put(suggestion, text);
        }
        return text;
    }

    public int start(String text) { return starts.getOrDefault(text, -1); }
}
