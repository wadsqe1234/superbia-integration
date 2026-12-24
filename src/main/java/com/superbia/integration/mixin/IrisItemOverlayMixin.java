package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.superbia.client.model.CosmicBakedModel;
import com.superbia.integration.client.IrisCosmicItemRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CosmicBakedModel.class)
public abstract class IrisItemOverlayMixin {
    @Shadow(remap = false)
    private ResourceLocation mask;

    @Inject(method = "renderAll", at = @At("RETURN"), remap = false)
    private void superbiaIntegration$bakedOverlay(ItemStack stack, ItemDisplayContext context, boolean leftHand,
                                                  PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                                  int packedOverlay, BakedModel model, CallbackInfo ci) {
        try {
            IrisCosmicItemRenderer.render(poseStack, buffers, packedLight, packedOverlay, this.mask, context);
        } catch (Throwable ignored) {
        }
    }
}
