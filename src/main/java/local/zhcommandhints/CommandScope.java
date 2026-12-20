package local.zhcommandhints;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;

/** Index of the first command character after a parsed run redirect. */
public record CommandScope(String input, int start) {
    public static final CommandScope ROOT = new CommandScope("", 1);

    public static CommandScope from(ParseResults<?> parse) {
        if (parse == null) return ROOT;
        String input = parse.getReader().getString();
        if (!input.startsWith("/")) return ROOT;
        int start = 1;
        for (var context = parse.getContext(); context != null; context = context.getChild()) {
            for (var part : context.getNodes()) {
                if (!(part.getNode() instanceof LiteralCommandNode<?> literal)
                        || !literal.getLiteral().equals("run")
                        || !(literal.getRedirect() instanceof RootCommandNode<?>)) continue;
                int end = part.getRange().getEnd();
                if (end < input.length() && input.charAt(end) == ' ') {
                    start = end + 1;
                    while (start < input.length() && input.charAt(start) == ' ') start++;
                }
            }
        }
        return start == 1 ? ROOT : new CommandScope(input, start);
    }
}
