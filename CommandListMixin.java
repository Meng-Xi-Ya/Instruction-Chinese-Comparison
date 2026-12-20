package local.zhcommandhints.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import local.zhcommandhints.CandidateLayout;
import local.zhcommandhints.CommandLabels;
import local.zhcommandhints.CommandScope;
import local.zhcommandhints.HintSettings;
import net.minecraft.class_332;
import net.minecraft.class_327;
import net.minecraft.class_342;
import net.minecraft.class_437;
import net.minecraft.class_4717;
import local.zhcommandhints.CandidateText;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.class_4717", remap = false)
public abstract class CommandListMixin implements CandidateLayout.Owner {
    @Shadow private ParseResults<?> field_21610;
    @Shadow private CompletableFuture<Suggestions> field_21611;
    @Shadow @Final private class_437 field_21598;
    @Shadow @Final private class_342 field_21599;
    @Shadow @Final private class_327 field_21600;
    @Shadow @Final @Mutable private int field_21604;
    @Shadow @Final private boolean field_21605;
    @Unique private CandidateLayout zhcommandhints$columns;
    @Unique private CommandScope zhcommandhints$commandScope;

    @Override
    public CommandScope zhcommandhints$scope() {
        return zhcommandhints$commandScope == null ? CommandScope.ROOT : zhcommandhints$commandScope;
    }

    @Override
    public CandidateLayout zhcommandhints$layout() { return zhcommandhints$columns; }

    @Inject(method = "method_23920(Z)V", at = @At("HEAD"), require = 1)
    private void zhcommandhints$prepare(boolean narrate, CallbackInfo callback) {
        zhcommandhints$columns = null;
        zhcommandhints$commandScope = CommandScope.from(field_21610);
        if (field_21611 == null || !field_21611.isDone()) return;
        Suggestions suggestions = field_21611.join();
        if (suggestions.isEmpty()) return;
        if (!field_21605) return;
        HintSettings settings = HintSettings.get();
        field_21604 = settings.suggestionRows(field_21598.field_22790);
        String contents = field_21599.method_1882();
        if (!settings.twoColumns() || !contents.startsWith("/")) return;
        zhcommandhints$columns = CandidateLayout.measure(field_21600, suggestions.getList(), contents,
                Math.min(field_21599.method_1859(), field_21598.field_22789 - 6), zhcommandhints$scope());
    }

    @Redirect(method = "method_23920(Z)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/class_327;method_1727(Ljava/lang/String;)I"),
            require = 1, allow = 1)
    private int zhcommandhints$measureWidth(class_327 font, String value) {
        return zhcommandhints$columns == null ? font.method_1727(value) : zhcommandhints$columns.width();
    }

    @Redirect(method = "method_23920(Z)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getText()Ljava/lang/String;"),
            require = 1, allow = 1)
    private String zhcommandhints$measureName(Suggestion suggestion) {
        if (zhcommandhints$columns != null) return suggestion.getText();
        String input = field_21610 == null ? "" : field_21610.getReader().getString();
        String text = suggestion.getText();
        return CommandLabels.format(text, CommandLabels.translation(text, suggestion.getRange().getStart(),
                input, zhcommandhints$scope()), HintSettings.order());
    }
}

@Mixin(targets = "net.minecraft.class_4717$class_464", remap = false)
abstract class CommandListRenderMixin {
    @Shadow @Final private String field_2768;
    @Shadow @Final private class_4717 field_21615;
    @Unique private final local.zhcommandhints.RowRanges zhcommandhints$ranges = new local.zhcommandhints.RowRanges();

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getText()Ljava/lang/String;"),
            require = 1, allow = 1)
    private String zhcommandhints$rowText(Suggestion suggestion) {
        return zhcommandhints$ranges.text(suggestion);
    }

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)V"),
            require = 1, allow = 1)
    private void zhcommandhints$draw(class_332 context, class_327 font, String text, int x, int y, int original) {
        CandidateLayout.Owner owner = (CandidateLayout.Owner) field_21615;
        String label = CommandLabels.translation(text, zhcommandhints$ranges.start(text),
                field_2768, owner.zhcommandhints$scope());
        CandidateLayout columns = owner.zhcommandhints$layout();
        if (columns != null) {
            columns.draw(context, font, text, label, HintSettings.get(), x, y, original);
            return;
        }
        context.method_27535(font, CandidateText.create(text, label, HintSettings.get(), original),
                x, y, original);
    }

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getTooltip()Lcom/mojang/brigadier/Message;"),
            require = 0)
    private com.mojang.brigadier.Message zhcommandhints$hideTooltip(Suggestion suggestion) {
        return null;
    }

}
