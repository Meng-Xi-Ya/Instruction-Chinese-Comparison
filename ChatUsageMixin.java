package local.zhcommandhints.mixin;

import local.zhcommandhints.UsageLabels;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.class_4717", remap = false)
public abstract class ChatUsageMixin {
    // Both calls read the same usage string: once to draw it and once to measure it.
    @Redirect(method = "method_23929(Lnet/minecraft/class_124;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/Map$Entry;getValue()Ljava/lang/Object;"),
            require = 2, allow = 2)
    private Object zhcommandhints$translateUsage(Map.Entry<?, ?> entry) {
        return UsageLabels.translate((String) entry.getValue());
    }
}

