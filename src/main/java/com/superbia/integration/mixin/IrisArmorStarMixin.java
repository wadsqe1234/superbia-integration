package com.superbia.integration.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.superbia.client.StarVeilLayer;
import com.superbia.client.SuperbiaArmorLayer;
import com.superbia.client.model.SuperbiaArmorModel;
import com.superbia.integration.client.IrisCompat;
import com.superbia.integration.client.IrisFallbackTypes;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SuperbiaArmorLayer.class)
public abstract class IrisArmorStarMixin {
    @Shadow(remap = false)
    private SuperbiaArmorModel outerModel;
    @Shadow(remap = false)
    private SuperbiaArmorModel innerModel;

    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void superbiaIntegration$armorStars(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                                                AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                                                float partialTick, float ageInTicks, float netHeadYaw, float headPitch,
                                                CallbackInfo ci) {
        if (!IrisCompat.fallbackActive()) return;
        try {
            if (!StarVeilLayer.wearsFullSet(player) || player.isInvisible()) return;
            SuperbiaArmorLayer self = (SuperbiaArmorLayer) (Object) this;
            EquipmentSlot[] slots = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HEAD};
            boolean anyOuter = false, anyInner = false;
            for (EquipmentSlot slot : slots) {
                boolean inner = slot == EquipmentSlot.LEGS;
                SuperbiaArmorModel model = inner ? this.innerModel : this.outerModel;
                self.getParentModel().copyPropertiesTo(model);
                model.showOnly(slot);
                RenderType rt = inner ? IrisFallbackTypes.ARMOR_INNER_TYPE : IrisFallbackTypes.ARMOR_OUTER_TYPE;
                VertexConsumer vc = buffers.getBuffer(rt);
                model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
                if (inner) anyInner = true; else anyOuter = true;
            }
            if (buffers instanceof MultiBufferSource.BufferSource bs) {
                if (anyInner) bs.endBatch(IrisFallbackTypes.ARMOR_INNER_TYPE);
                if (anyOuter) bs.endBatch(IrisFallbackTypes.ARMOR_OUTER_TYPE);
            }
        } catch (Throwable ignored) {
        }
    }
}
