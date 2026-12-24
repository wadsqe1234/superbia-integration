package com.superbia.integration.mixin;

import com.superbia.client.NukeClientEffects;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisNukeRenderer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NukeClientEffects.class)
public abstract class IrisNukeMixin {
    @Inject(method = "onRenderLevelStage", at = @At("HEAD"), cancellable = true, remap = false)
    private static void superbiaIntegration$nukeFallback(RenderLevelStageEvent event, CallbackInfo ci) {
        if (IrisCompat.fallbackActive()) {
            ci.cancel();
            try {
                IrisNukeRenderer.render(event);
            } catch (Throwable ignored) {
            }
        }
    }
}
