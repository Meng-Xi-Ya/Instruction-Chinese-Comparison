package local.zhcommandhints;

import java.util.regex.Pattern;
import net.minecraft.class_1074;

final class ArgumentLabels {
    private static final Pattern RESOURCE = Pattern.compile("([a-z0-9_.-]+):([a-z0-9_./-]+)");

    private ArgumentLabels() {}

    static String translate(String value) {
        String selector = switch (value) {
            case "@a" -> "所有玩家";
            case "@e" -> "所有实体";
            case "@n" -> "距离最近的实体";
            case "@p" -> "距离最近的玩家";
            case "@r" -> "随机玩家";
            case "@s" -> "命令执行者";
            default -> null;
        };
        if (selector != null) return selector;

        var match = RESOURCE.matcher(value);
        if (!match.matches()) return null;
        String suffix = match.group(1) + "." + match.group(2).replace('/', '.');
        String itemKey = "item." + suffix;
        String itemName = class_1074.method_4662(itemKey);
        if (!itemName.equals(itemKey)) return itemName;
        String blockKey = "block." + suffix;
        String blockName = class_1074.method_4662(blockKey);
        return blockName.equals(blockKey) ? null : blockName;
    }
}
