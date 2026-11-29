package local.zhcommandhints;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

final class CommandCatalog {
    private static final int MAX_PATHS = 16_384;

    private CommandCatalog() {}

    static SortedSet<String> paths(CommandNode<?> root) {
        SortedSet<String> paths = new TreeSet<>();
        collect(root, "", paths);
        return Collections.unmodifiableSortedSet(paths);
    }

    private static void collect(CommandNode<?> node, String prefix, SortedSet<String> paths) {
        for (CommandNode<?> child : node.getChildren()) {
            if (paths.size() == MAX_PATHS) return;
            if (!(child instanceof LiteralCommandNode<?> literal)) continue;
            String path = prefix + literal.getLiteral();
            if (path.length() <= CustomLabels.PATH_LIMIT + 1 && paths.add(path)) {
                collect(child, path + " ", paths);
            }
        }
    }
}
