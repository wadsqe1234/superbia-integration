package com.superbia.integration.mixin;

import com.superbia.client.DarkMatterShieldEffect;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisShieldRenderer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DarkMatterShieldEffect.class)
public abstract class IrisShieldMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private static void superbiaIntegration$shieldFallback(RenderLevelStageEvent event, CallbackInfo ci) {
        if (IrisCompat.fallbackActive()) {
            ci.cancel();
            try {
                IrisShieldRenderer.render(event);
            } catch (Throwable ignored) {
            }
        }
    }
}
