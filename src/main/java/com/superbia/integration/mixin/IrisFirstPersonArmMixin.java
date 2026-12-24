package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.client.StarVeilLayer;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the baked star veil on first-person arms and sleeves. */
@Mixin(PlayerRenderer.class)
public abstract class IrisFirstPersonArmMixin {
    @Inject(method = "renderRightHand", at = @At("TAIL"))
    private void superbiaIntegration$rightArm(PoseStack poseStack, MultiBufferSource buffers, int light,
                                              AbstractClientPlayer player, CallbackInfo ci) {
        siDrawArm(false, poseStack, buffers, light, player);
    }

    @Inject(method = "renderLeftHand", at = @At("TAIL"))
    private void superbiaIntegration$leftArm(PoseStack poseStack, MultiBufferSource buffers, int light,
                                             AbstractClientPlayer player, CallbackInfo ci) {
        siDrawArm(true, poseStack, buffers, light, player);
    }

    private void siDrawArm(boolean left, PoseStack poseStack, MultiBufferSource buffers, int light, AbstractClientPlayer player) {
        if (!IrisCompat.fallbackActive()) return;
        try {
            if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) return;
            if (!StarVeilLayer.wearsFullSet(player) || player.isInvisible()) return;
            PlayerRenderer self = (PlayerRenderer) (Object) this;
            if (!(self.getModel() instanceof PlayerModel<?> raw)) return;
            @SuppressWarnings("unchecked")
            PlayerModel<AbstractClientPlayer> model = (PlayerModel<AbstractClientPlayer>) raw;
            var type = IrisFallbackTypes.currentArmorStarType();
            VertexConsumer vc = buffers.getBuffer(type);
            (left ? model.leftArm : model.rightArm).render(poseStack, vc, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            (left ? model.leftSleeve : model.rightSleeve).render(poseStack, vc, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            if (buffers instanceof MultiBufferSource.BufferSource bs) bs.endBatch(type);
        } catch (Throwable ignored) {
        }
    }
}
