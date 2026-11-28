package local.zhcommandhints;

import java.util.Map;
import java.util.regex.Pattern;

public final class UsageLabels {
    private static final Pattern PARAMETER = Pattern.compile("<([A-Za-z0-9_]+)>");
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("destination", "目的地"), Map.entry("targets", "目标"),
            Map.entry("target", "目标"), Map.entry("entity", "实体"),
            Map.entry("entities", "实体"), Map.entry("players", "玩家"),
            Map.entry("player", "玩家"), Map.entry("location", "坐标"),
            Map.entry("pos", "坐标"), Map.entry("position", "坐标"),
            Map.entry("rotation", "朝向"), Map.entry("facingLocation", "面向的坐标"),
            Map.entry("facingEntity", "面向的实体"), Map.entry("item", "物品"),
            Map.entry("count", "数量"), Map.entry("block", "方块"),
            Map.entry("from", "起点"), Map.entry("to", "终点"),
            Map.entry("start", "起点"), Map.entry("end", "终点"),
            Map.entry("mode", "模式"), Map.entry("gamemode", "游戏模式"),
            Map.entry("effect", "效果"), Map.entry("seconds", "秒数"),
            Map.entry("amplifier", "效果等级值"), Map.entry("hideParticles", "隐藏粒子"),
            Map.entry("enchantment", "附魔"), Map.entry("level", "等级"),
            Map.entry("message", "消息"), Map.entry("time", "时间"),
            Map.entry("duration", "持续时间"), Map.entry("value", "值"),
            Map.entry("amount", "数值"), Map.entry("objective", "计分项"),
            Map.entry("team", "队伍"), Map.entry("name", "名称"),
            Map.entry("path", "数据路径"), Map.entry("nbt", "NBT 数据"));

    private UsageLabels() {}

    public static String translate(String usage) {
        return PARAMETER.matcher(usage).replaceAll(match ->
                "<" + LABELS.getOrDefault(match.group(1), match.group(1)) + ">");
    }
}
