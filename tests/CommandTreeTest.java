package local.zhcommandhints;

import java.util.HashSet;
import java.util.Set;

public final class CommandTreeTest {
    private static void check(boolean passed, String name) {
        if (!passed) throw new AssertionError(name);
    }

    public static void main(String[] args) {
        var paths = Set.of("time", "time set", "time set day", "chunky", "chunky pause", "worldedit:foo", "custom");
        var toggled = new HashSet<String>();
        var defaultView = CommandTree.view(paths, p -> true, false, toggled);
        check(defaultView.total() == 7 && defaultView.matches() == 7, "total independent from collapsed rows");
        check(defaultView.rows().getFirst().text().equals("原版"), "vanilla first");
        check(defaultView.rows().stream().anyMatch(row -> row.text().equals("WorldEdit")), "namespace mapping");
        check(defaultView.rows().stream().anyMatch(row -> row.text().equals("来源未识别")), "unknown mapping");
        check(defaultView.rows().stream().noneMatch(row -> row.id().equals("p:time set")), "default collapsed");
        toggled.add("p:time");
        var expanded = CommandTree.view(paths, p -> true, false, toggled);
        check(expanded.rows().stream().anyMatch(row -> row.id().equals("p:time set")), "branch expands");
        check(expanded.rows().stream().noneMatch(row -> row.id().equals("p:time set day")), "nested branch still closed");
        var filtered = CommandTree.view(paths, p -> p.equals("time set day"), true, toggled);
        check(filtered.total() == 7 && filtered.matches() == 1 && filtered.rows().size() == 4, "filtered statistics");
        check(filtered.rows().get(1).path() == null && filtered.rows().get(2).path() == null, "context rows are not extra matches");
        check(filtered.rows().getLast().path().equals("time set day"), "filter reveals deep match");
        check(expanded.equals(CommandTree.view(paths, p -> true, false, toggled)), "expansion restored");
        System.out.println("CommandTreeTest passed");
    }
}
