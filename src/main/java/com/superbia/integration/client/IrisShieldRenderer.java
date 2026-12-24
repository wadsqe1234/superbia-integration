package com.superbia.integration.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.util.Map;

/** Renders the baked energy shield ellipsoid with fixed scale and strength-driven fade. */
public final class IrisShieldRenderer {
    private IrisShieldRenderer() {}

    private static final float CENTER_Y = 0.98F, RX = 1.05F, RY = 1.16F, RZ = 1.05F;
    private static final int STACKS = 24, SLICES = 36;

    private static final Field STATES;
    static {
        try {
            STATES = Class.forName("com.superbia.client.DarkMatterShieldEffect").getDeclaredField("STATES");
            STATES.setAccessible(true);
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    private static float strengthOf(Object state, float partial) throws Exception {
        Class<?> c = state.getClass();
        Field fp = c.getDeclaredField("previous"); fp.setAccessible(true);
        Field fc = c.getDeclaredField("current"); fc.setAccessible(true);
        float prev = fp.getFloat(state), cur = fc.getFloat(state);
        return Mth.clamp(prev + (cur - prev) * partial, 0.0F, 1.0F);
    }

    public static void render(RenderLevelStageEvent event) {
        if (!IrisCompat.fallbackActive()) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        Object rawStates;
        try {
            rawStates = STATES.get(null);
        } catch (Throwable t) {
            return;
        }
        if (!(rawStates instanceof Map<?, ?> states) || states.isEmpty()) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camPos = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        int frame = IrisFallbackTypes.frame();
        boolean any = false;
        for (AbstractClientPlayer player : level.players()) {
            if (player.isRemoved() || player.isSpectator()) continue;
            if (player == mc.player && mc.options.getCameraType().isFirstPerson()) continue;
            Object state = states.get(player.getId());
            if (state == null) continue;
            float strength;
            try {
                strength = strengthOf(state, partial);
            } catch (Throwable t) {
                continue;
            }
            if (strength <= 0.001F) continue;
            Vec3 rp = player.getPosition(partial);
            pose.pushPose();
            pose.translate(rp.x - camPos.x, rp.y - camPos.y, rp.z - camPos.z);
            VertexConsumer vc = buffers.getBuffer(IrisFallbackTypes.SHIELD_TYPE);
            shell(vc, pose, pose.last().pose(), strength, frame);
            pose.popPose();
            any = true;
        }
        if (any) buffers.endBatch(IrisFallbackTypes.SHIELD_TYPE);

        // Baked main shell only; a vertex-colored rim shell fogged the lattice under MakeUp.
    }

    private static void shell(VertexConsumer vc, PoseStack pose, Matrix4f m, float strength, int frame) {
        float rx = RX, ry = RY, rz = RZ;
        for (int i = 0; i < STACKS; i++) {
            float phi0 = (float) (Math.PI * i / STACKS), phi1 = (float) (Math.PI * (i + 1) / STACKS);
            for (int j = 0; j < SLICES; j++) {
                float th0 = (float) (Math.PI * 2 * j / SLICES), th1 = (float) (Math.PI * 2 * (j + 1) / SLICES);
                vertex(vc, pose, m, rx, ry, rz, phi0, th0, strength, frame);
                vertex(vc, pose, m, rx, ry, rz, phi1, th0, strength, frame);
                vertex(vc, pose, m, rx, ry, rz, phi1, th1, strength, frame);
                vertex(vc, pose, m, rx, ry, rz, phi0, th1, strength, frame);
            }
        }
    }

    private static void vertex(VertexConsumer vc, PoseStack pose, Matrix4f m, float rx, float ry, float rz,
                               float phi, float theta, float strength, int frame) {
        float sp = Mth.sin(phi), cp = Mth.cos(phi), st = Mth.sin(theta), ct = Mth.cos(theta);
        float lx = rx * sp * ct, ly = CENTER_Y + ry * cp, lz = rz * sp * st;
        float u = theta / 6.2831855F;
        float v = (frame + phi / 3.1415927F) / 8.0F;
        int a = Mth.clamp(Math.round(strength * 255.0F), 0, 255);
        vc.addVertex(m, lx, ly, lz).setColor(255, 255, 255, a).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880)
                .setNormal(pose.last(), sp * ct, cp, sp * st);
    }
}
