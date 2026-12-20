package local.zhcommandhints;

import java.util.*;
import local.zhcommandhints.CommandTree.Group;

final class CommandSources {
    private static final Set<String> VANILLA = words("advancement attribute ban ban-ip banlist bossbar clear clone damage data datapack debug defaultgamemode deop dialog difficulty effect enchant execute experience fetchprofile fill fillbiome forceload function gamemode gamerule give help item jfr kick kill list locate loot me msg op pardon pardon-ip particle perf place playsound publish random recipe reload return ride rotate save-all save-off save-on say schedule scoreboard seed setblock setidletimeout setworldspawn spawnpoint spectate spreadplayers stop stopsound summon tag team teammsg teleport tell tellraw test tick time title tm tp transfer trigger version w waypoint weather whitelist worldborder xp");
    private static final Group VANILLA_GROUP = new Group(0, "原版");
    private static final Group UNKNOWN_GROUP = new Group(2, "来源未识别");
    private static Set<String> words(String words) { return Set.of(words.split(" ")); }

    static Group source(String path) {
        String root = path.split(" ", 2)[0].toLowerCase(Locale.ROOT);
        int colon = root.indexOf(':');
        if (colon > 0) {
            String namespace = root.substring(0, colon);
            if (namespace.equals("minecraft")) return VANILLA_GROUP;
            return new Group(1, CommandProfile.get("source.namespace." + namespace, namespace));
        }
        if (VANILLA.contains(root)) return VANILLA_GROUP;
        String owner = CommandProfile.get("source.root." + root, null);
        return owner == null ? UNKNOWN_GROUP : new Group(1, owner);
    }
}
