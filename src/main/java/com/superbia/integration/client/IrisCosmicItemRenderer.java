package com.superbia.integration.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/**
 * 物品 cosmic 星空层的烘焙回退，沿用旧版 2.1.5 的调参实现：
 * 在物品姿态空间绘制一整张 1×1 星幕四边形（z=0.532 或 0.468），采样该物品的 48 帧（盔甲图标 16 帧）
 * 动态星空序列贴图；因此 GUI、手持（第一/第三人称）、掉落、展示框等所有显示上下文一致可见。
 * 仅对核心 CosmicBakedModel 映射的同一批模型生效。
 */
public final class IrisCosmicItemRenderer {
    private IrisCosmicItemRenderer() {}

    private static String itemForMask(String stem) {
        return switch (stem) {
            case "superbia_sword_blade" -> "sword";
            case "superbia_pickaxe_head" -> "pickaxe";
            case "superbia_axe_head" -> "axe";
            case "superbia_shovel_head" -> "shovel";
            case "superbia_hoe_head" -> "hoe";
            case "superbia_bow_head", "superbia_bow_pulling_0", "superbia_bow_pulling_1", "superbia_bow_pulling_2" -> "bow";
            case "superbia_ingot" -> "ingot";
            case "superbia_nugget" -> "nugget";
            case "superbia_helmet" -> "helmet";
            case "superbia_chestplate" -> "chestplate";
            case "superbia_leggings" -> "leggings";
            case "superbia_boots" -> "boots";
            default -> null;
        };
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay,
                              ResourceLocation mask, ItemDisplayContext context) {
        if (!IrisCompat.fallbackActive() || mask == null) return;
        String path = mask.getPath();
        String stem = path.substring(path.lastIndexOf('/') + 1);
        if (stem.endsWith("_mask")) stem = stem.substring(0, stem.length() - 5);
        String key = itemForMask(stem);
        if (key == null) return;
        IrisFallbackTypes.Overlay overlay = IrisFallbackTypes.itemOverlay(key);
        if (overlay == null) return;
        int frame = (int) ((Util.getMillis() / overlay.frameMs()) % overlay.frames());
        if (frame < 0) frame += overlay.frames();
        float v0 = (float) frame / overlay.frames();
        float v1 = (float) (frame + 1) / overlay.frames();
        float z;
        if (context == ItemDisplayContext.GUI) {
            z = 0.532F;
        } else {
            Matrix4f inv = new Matrix4f((Matrix4fc) poseStack.last().pose()).invert();
            Vector3f eyeLocal = inv.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
            z = eyeLocal.z >= 0.5F ? 0.532F : 0.468F;
        }
        VertexConsumer consumer = buffers.getBuffer(overlay.type());
        Matrix4f m = poseStack.last().pose();
        consumer.addVertex(m, 0.0F, 1.0F, z).setColor(255, 255, 255, 255).setUv(0.0F, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(m, 1.0F, 1.0F, z).setColor(255, 255, 255, 255).setUv(1.0F, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(m, 1.0F, 0.0F, z).setColor(255, 255, 255, 255).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(m, 0.0F, 0.0F, z).setColor(255, 255, 255, 255).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
    }
}
