package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.ModItems;
import com.superbia.client.SuperbiaWolfArmorLayer;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Under Iris, replaces the core wolf-armor starfield layer with the baked 16-frame star overlay.
 * The vanilla base armor layer still draws the Superbia wolf armor texture underneath.
 */
@Mixin(SuperbiaWolfArmorLayer.class)
public abstract class IrisWolfArmorFallbackMixin {
    @Shadow(remap = false)
    private WolfModel<Wolf> armorModel;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void siRenderWolfArmorStars(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                        Wolf wolf, float limbSwing, float limbSwingAmount, float partialTick,
                                        float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!IrisCompat.fallbackActive()) {
            return;
        }
        ci.cancel();
        try {
            ItemStack armor = wolf.getBodyArmorItem();
            if (!armor.is(ModItems.SUPERBIA_WOLF_ARMOR.get())) {
                return;
            }
            MultiBufferSource.BufferSource bufferSource = buffers instanceof MultiBufferSource.BufferSource bs ? bs : null;
            if (bufferSource != null) {
                bufferSource.endBatch();
            }
            SuperbiaWolfArmorLayer self = (SuperbiaWolfArmorLayer) (Object) this;
            self.getParentModel().copyPropertiesTo(this.armorModel);
            this.armorModel.prepareMobModel(wolf, limbSwing, limbSwingAmount, partialTick);
            this.armorModel.setupAnim(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            RenderType type = IrisFallbackTypes.currentWolfArmorStarType();
            VertexConsumer consumer = buffers.getBuffer(type);
            this.armorModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
            if (bufferSource != null) {
                bufferSource.endBatch(type);
            }
        } catch (Throwable ignored) {
        }
    }
}
