package local.zhcommandhints;

import java.util.*;
import java.util.function.Predicate;

final class CommandTree {
    private static final Comparator<Group> GROUP_ORDER = Comparator.comparingInt(Group::rank)
            .thenComparing(Group::label, String.CASE_INSENSITIVE_ORDER).thenComparing(Group::label);

    record Group(int rank, String label) {}
    record Row(String id, String text, String path, int depth, boolean group, boolean branch,
               boolean expanded, int descendants) {}
    record View(List<Row> rows, int total, int matches) {}

    static Group source(String path) {
        return CommandSources.source(path);
    }

    static View view(Set<String> paths, Predicate<String> accepts, boolean filtering, Set<String> toggled) {
        Map<Group, Node> groups = new TreeMap<>(GROUP_ORDER);
        int matches = 0;
        for (String path : paths) {
            if (!accepts.test(path)) continue;
            matches++;
            Group group = source(path);
            Node parent = groups.computeIfAbsent(group, g -> new Node("g:" + g.rank + ":" + g.label, g.label));
            parent.entries++;
            String prefix = "";
            for (String part : path.split(" ")) {
                prefix = prefix.isEmpty() ? part : prefix + " " + part;
                String id = "p:" + prefix;
                parent = parent.children.computeIfAbsent(part, token -> new Node(id, token));
                parent.entries++;
            }
            parent.path = path;
        }
        List<Row> rows = new ArrayList<>();
        groups.values().forEach(group -> group.flatten(rows, 0, filtering, toggled));
        return new View(List.copyOf(rows), paths.size(), matches);
    }

    private static final class Node {
        final String id;
        final String text;
        final Map<String, Node> children = new TreeMap<>();
        String path;
        int entries;

        Node(String id, String text) { this.id = id; this.text = text; }

        void flatten(List<Row> rows, int depth, boolean filtering, Set<String> toggled) {
            boolean group = depth == 0;
            boolean branch = !children.isEmpty();
            boolean expanded = branch && (filtering || (group != toggled.contains(id)));
            rows.add(new Row(id, depth == 1 ? "/" + text : text, path, depth, group, branch,
                    expanded, entries - (path == null ? 0 : 1)));
            if (expanded) children.values().forEach(child -> child.flatten(rows, depth + 1, filtering, toggled));
        }
    }
}
