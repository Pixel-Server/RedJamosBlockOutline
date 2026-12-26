package dev.blockoutline.mixin;

import dev.blockoutline.Config;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the vanilla outline while the custom one is enabled. */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "renderBlockOutline", at = @At("HEAD"), cancellable = true)
    private void blockoutline$hideVanilla(CallbackInfo ci) {
        if (Config.get().enabled) ci.cancel();
    }
}
