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

/** Draws a baked star-overlay quad in item pose space using the item's animation strip. */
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
            case "superbia_horse_armor" -> "horse_armor";
            case "superbia_wolf_armor" -> "wolf_armor";
            case "pride_origin_core" -> "origin_core";
            default -> null;
        };
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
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
        // Origin Core rotates with camera yaw/pitch like the shader's far layer; GUI stays unrotated.
        float cs = 1.0F;
        float sn = 0.0F;
        if ("origin_core".equals(key) && context != ItemDisplayContext.GUI) {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if (mc != null && mc.gameRenderer != null) {
                var cam = mc.gameRenderer.getMainCamera();
                double ang = Math.toRadians(cam.getYRot()) * 0.75 + Math.toRadians(cam.getXRot()) * 0.22;
                cs = (float) Math.cos(ang);
                sn = (float) Math.sin(ang);
            }
        }
        float[] xs = {0.0F, 1.0F, 1.0F, 0.0F};
        float[] ys = {1.0F, 1.0F, 0.0F, 0.0F};
        float[] us = {0.0F, 1.0F, 1.0F, 0.0F};
        float[] vs = {v0, v0, v1, v1};
        for (int i = 0; i < 4; i++) {
            float dx = xs[i] - 0.5F;
            float dy = ys[i] - 0.5F;
            float rx = 0.5F + cs * dx - sn * dy;
            float ry = 0.5F + sn * dx + cs * dy;
            consumer.addVertex(m, rx, ry, z).setColor(255, 255, 255, 255).setUv(us[i], vs[i])
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(0.0F, 0.0F, 1.0F);
        }
    }
}
