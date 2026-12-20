package local.zhcommandhints;

import com.mojang.brigadier.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import static com.mojang.brigadier.builder.LiteralArgumentBuilder.literal;
import static com.mojang.brigadier.builder.RequiredArgumentBuilder.argument;

public final class CommandScopeTest {
    public static void main(String[] args) {
        var dispatcher = new CommandDispatcher<Object>();
        var execute = dispatcher.register(literal("execute").then(literal("run").redirect(dispatcher.getRoot())));
        execute.addChild(literal("as").then(argument("name", StringArgumentType.string())
                .fork(execute, ctx -> java.util.List.of(ctx.getSource()))).build());
        dispatcher.register(literal("return").then(literal("run").redirect(dispatcher.getRoot())));
        dispatcher.register(literal("say").then(argument("message", StringArgumentType.greedyString())));
        for (String line : new String[]{"/execute run |", "/execute as run run |weather clear",
                "/execute as \"a run b\" run execute run |gamemode creative", "/|say foo run bar",
                "/|execute as run ", "/execute run |say run test", "/|execute run", "/return run |say hello"}) {
            var input = new StringReader(line.replace("|", ""));
            input.skip();
            var scope = CommandScope.from(dispatcher.parse(input, new Object()));
            if (scope.start() != line.indexOf('|')) throw new AssertionError(line + " " + scope);
        }
        var ranges = new RowRanges();
        var first = new com.mojang.brigadier.suggestion.Suggestion(
                com.mojang.brigadier.context.StringRange.at(5), "same");
        var second = new com.mojang.brigadier.suggestion.Suggestion(
                com.mojang.brigadier.context.StringRange.at(9), "same");
        String a = ranges.text(first);
        String b = ranges.text(second);
        if (ranges.start(b) != 9 || ranges.start(a) != 5 || ranges.start(ranges.text(second)) != 9
                || !a.equals(b)) throw new AssertionError("mixed ranges");
        System.out.println("CommandScopeTest passed");
    }
}
