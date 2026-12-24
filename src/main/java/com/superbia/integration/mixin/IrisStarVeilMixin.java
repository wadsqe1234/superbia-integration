package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.client.StarVeilLayer;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StarVeilLayer.class)
public abstract class IrisStarVeilMixin {
    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void superbiaIntegration$veil(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                          AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                                          float partialTick, float ageInTicks, float netHeadYaw, float headPitch,
                                          CallbackInfo ci) {
        if (!IrisCompat.fallbackActive()) return;
        try {
            if (!StarVeilLayer.wearsFullSet(player) || player.isInvisible()) return;
            PlayerModel<AbstractClientPlayer> model = ((StarVeilLayer) (Object) this).getParentModel();
            var type = IrisFallbackTypes.currentArmorStarType();
            VertexConsumer vc = buffers.getBuffer(type);
            model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(type);
        } catch (Throwable ignored) {
        }
    }
}
