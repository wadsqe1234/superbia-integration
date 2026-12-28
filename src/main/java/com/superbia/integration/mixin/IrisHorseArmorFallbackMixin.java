package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.ModItems;
import com.superbia.client.SuperbiaHorseArmorLayer;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Under Iris, replaces the core horse-armor starfield layer with the baked 16-frame star overlay.
 * The vanilla base armor layer still draws the Superbia horse armor texture underneath.
 */
@Mixin(SuperbiaHorseArmorLayer.class)
public abstract class IrisHorseArmorFallbackMixin {
    @Shadow(remap = false)
    private HorseModel<Horse> armorModel;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void siRenderHorseArmorStars(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                         Horse horse, float limbSwing, float limbSwingAmount, float partialTick,
                                         float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!IrisCompat.fallbackActive()) {
            return;
        }
        ci.cancel();
        try {
            ItemStack armor = horse.getBodyArmorItem();
            if (!armor.is(ModItems.SUPERBIA_HORSE_ARMOR.get())) {
                return;
            }
            MultiBufferSource.BufferSource bufferSource = buffers instanceof MultiBufferSource.BufferSource bs ? bs : null;
            if (bufferSource != null) {
                bufferSource.endBatch();
            }
            SuperbiaHorseArmorLayer self = (SuperbiaHorseArmorLayer) (Object) this;
            self.getParentModel().copyPropertiesTo(this.armorModel);
            this.armorModel.prepareMobModel(horse, limbSwing, limbSwingAmount, partialTick);
            this.armorModel.setupAnim(horse, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            RenderType type = IrisFallbackTypes.currentHorseArmorStarType();
            VertexConsumer consumer = buffers.getBuffer(type);
            this.armorModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            if (bufferSource != null) {
                bufferSource.endBatch(type);
            }
        } catch (Throwable ignored) {
        }
    }
}
