package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.client.SuperbiaWingLayer;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.Map;

@Mixin(SuperbiaWingLayer.class)
public abstract class IrisWingMixin {
    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void superbiaIntegration$wings(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                           AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch,
                                           CallbackInfo ci) {
        if (!IrisCompat.fallbackActive()) return;
        try {
            Class<?> c = SuperbiaWingLayer.class;
            Field ff = c.getDeclaredField("fades");
            ff.setAccessible(true);
            if (!(ff.get(this) instanceof Map<?, ?> fades)) return;
            Object state = fades.get(player.getUUID());
            if (state == null) return;
            Field fadeField = state.getClass().getDeclaredField("fade");
            fadeField.setAccessible(true);
            float fade = fadeField.getFloat(state);
            if (fade <= 0.0F) return;
            Field rootField = c.getDeclaredField("WING_ROOT");
            rootField.setAccessible(true);
            ModelPart root = (ModelPart) rootField.get(null);
            int fadeAlpha = Math.min(255, (int) (fade * 255.0F));
            VertexConsumer vc = buffers.getBuffer(IrisFallbackTypes.WINGS_TYPE);
            root.render(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, (fadeAlpha << 24) | 0xFFFFFF);
            if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(IrisFallbackTypes.WINGS_TYPE);
        } catch (Throwable ignored) {
        }
    }
}
