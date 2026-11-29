package local.zhcommandhints.mixin;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import local.zhcommandhints.CommandLabels;
import local.zhcommandhints.HintSettings;
import net.minecraft.class_332;
import net.minecraft.class_327;
import local.zhcommandhints.CandidateText;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.class_4717", remap = false)
public abstract class CommandListMixin {
    @Shadow private ParseResults<?> field_21610;

    @Redirect(method = "method_23920(Z)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getText()Ljava/lang/String;"),
            require = 1, allow = 1)
    private String zhcommandhints$measureName(Suggestion suggestion) {
        String input = field_21610 == null ? "" : field_21610.getReader().getString();
        return CommandLabels.display(suggestion.getText(), suggestion.getRange().getStart(), input);
    }
}

@Mixin(targets = "net.minecraft.class_4717$class_464", remap = false)
abstract class CommandListRenderMixin {
    @Shadow @Final private String field_2768;
    @Unique private String zhcommandhints$label;

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_25303(Lnet/minecraft/class_327;Ljava/lang/String;III)V"),
            require = 1, allow = 1)
    private void zhcommandhints$draw(class_332 context, class_327 font, String text, int x, int y, int original) {
        context.method_27535(font, CandidateText.create(text, zhcommandhints$label, HintSettings.get(), original),
                x, y, original);
    }

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getTooltip()Lcom/mojang/brigadier/Message;"),
            require = 0)
    private com.mojang.brigadier.Message zhcommandhints$hideTooltip(Suggestion suggestion) {
        return null;
    }

    @Redirect(method = "method_2373(Lnet/minecraft/class_332;II)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/suggestion/Suggestion;getText()Ljava/lang/String;"),
            require = 1, allow = 1)
    private String zhcommandhints$displayName(Suggestion suggestion) {
        String original = suggestion.getText();
        zhcommandhints$label = CommandLabels.translation(original, suggestion.getRange().getStart(), field_2768);
        return original;
    }
}
