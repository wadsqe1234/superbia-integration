package com.superbia.integration.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Quaternionf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the baked annihilation-cloud fallback (8-frame smoke/glow flipbooks)
 * from the core's blast state.
 */
public final class IrisNukeRenderer {
    private IrisNukeRenderer() {}

    static final class FB {
        ResourceLocation dimension;
        double x, y, z;
        long seed;
        int age;
    }

    private static final Field BLASTS;
    static {
        try {
            BLASTS = Class.forName("com.superbia.client.NukeClientEffects").getDeclaredField("BLASTS");
            BLASTS.setAccessible(true);
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    private static List<FB> snapshot() {
        List<FB> out = new ArrayList<>();
        try {
            Object raw = BLASTS.get(null);
            if (!(raw instanceof List<?> list)) return out;
            for (Object o : list) {
                if (o == null) continue;
                Class<?> c = o.getClass();
                FB fb = new FB();
                fb.dimension = (ResourceLocation) field(c, o, "dimension");
                fb.x = (Double) field(c, o, "x"); fb.y = (Double) field(c, o, "y"); fb.z = (Double) field(c, o, "z");
                fb.seed = (Long) field(c, o, "seed");
                fb.age = (Integer) field(c, o, "age");
                out.add(fb);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static Object field(Class<?> c, Object o, String name) throws Exception {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        List<FB> blasts = snapshot();
        if (blasts.isEmpty()) return;
        ResourceLocation dim = level.dimension().location();
        boolean any = false;
        for (FB b : blasts) if (b.dimension.equals(dim) && b.age >= 0) { any = true; break; }
        if (!any) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        Quaternionf rot = event.getCamera().rotation();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        VertexConsumer smoke = buffers.getBuffer(IrisFallbackTypes.SMOKE_TYPE);
        for (FB b : blasts) {
            if (!b.dimension.equals(dim)) continue;
            float t = (b.age + partial) / 20.0F;
            if (t > 13.0F) continue;
            renderCloud(pose, smoke, cam, rot, b, t, false);
        }
        buffers.endBatch(IrisFallbackTypes.SMOKE_TYPE);

        VertexConsumer glow = buffers.getBuffer(IrisFallbackTypes.GLOW_TYPE);
        for (FB b : blasts) {
            if (!b.dimension.equals(dim)) continue;
            float t = (b.age + partial) / 20.0F;
            if (t > 13.0F) continue;
            renderCloud(pose, glow, cam, rot, b, t, true);
        }
        buffers.endBatch(IrisFallbackTypes.GLOW_TYPE);
    }

    private static void renderCloud(PoseStack pose, VertexConsumer vc, Vec3 cam, Quaternionf rot,
                                    FB b, float t, boolean glowPass) {
        long seed = b.seed;
        float fadeOut = 1.0F - Mth.clamp((t - 8.0F) / 5.0F, 0.0F, 1.0F);
        if (fadeOut <= 0.005F) {
            return;
        }
        float rise = smooth(Mth.clamp(t / 4.2F, 0.0F, 1.0F));
        float capY = 26.0F + 46.0F * rise;
        float capR = 12.0F + 52.0F * smooth(Mth.clamp(t / 4.0F, 0.0F, 1.0F));
        double bx = b.x, by = b.y, bz = b.z;

        // Incandescent core and accretion disk (glow).
        float fireFade = 1.0F - Mth.clamp((t - 2.2F) / 3.8F, 0.0F, 1.0F);
        if (glowPass && fireFade > 0.01F) {
            float diskT = smooth(Mth.clamp(t / 1.8F, 0.0F, 1.0F));
            for (int i = 0; i < 8; i++) {
                float h1 = hash(seed, i, 101), h2 = hash(seed, i, 102), h3 = hash(seed, i, 103);
                float a = h1 * 6.2831855F;
                float rad = h2 * 10.0F * diskT;
                int col = i % 3 == 0 ? 0xFFFFFF : (i % 3 == 1 ? 0xFFF0FF : 0xE8C8FF);
                double px = bx + Mth.cos(a) * rad;
                double pz = bz + Mth.sin(a) * rad;
                double py = by + 9.0F + (h3 - 0.5F) * 8.0F;
                puff(pose, vc, cam, rot, px, py, pz, 13.0F + 9.0F * h3, col, (int) (200.0F * fireFade));
            }
            float diskR = 8.0F + 58.0F * diskT;
            for (int arm = 0; arm < 2; arm++) {
                for (int i = 0; i < 22; i++) {
                    float s = (i + 0.5F) / 22.0F;
                    float h1 = hash(seed, i, 110 + arm * 17), h2 = hash(seed, i, 120 + arm * 17);
                    float spin = arm == 0 ? t * 0.9F : -t * 0.75F;
                    float ang = arm * 3.1415927F + s * 8.4F + spin + (h1 - 0.5F) * 0.25F;
                    float rr = 5.0F + diskR * s * (0.85F + 0.2F * h2);
                    double px = bx + Mth.cos(ang) * rr;
                    double pz = bz + Mth.sin(ang) * rr * 0.72F;
                    double py = by + 10.0F + 13.0F * diskT + Mth.sin(ang + t * 2.0F) * 2.2F + (h2 - 0.5F) * 3.0F;
                    int col = mix(0xFFFFFF, 0xE2A6FF, Mth.clamp(s * 1.3F, 0.0F, 1.0F));
                    col = mix(col, 0xB56CFF, Mth.clamp((s - 0.55F) * 1.8F, 0.0F, 1.0F));
                    int alpha = (int) (fireFade * (155.0F + 60.0F * h1) * (1.0F - 0.35F * s));
                    puff(pose, vc, cam, rot, px, py, pz, 5.0F + 7.5F * s, col, alpha);
                }
            }
        }

        // Twin rising smoke columns (smoke).
        float stemTop = capY - 12.0F;
        if (!glowPass && t > 0.3F && stemTop > 4.0F) {
            float stemAppear = smooth(Mth.clamp((t - 0.3F) / 2.0F, 0.0F, 1.0F));
            for (int arm = 0; arm < 2; arm++) {
                for (int i = 0; i < 30; i++) {
                    float s = (i + 0.5F) / 30.0F;
                    float h1 = hash(seed, i, 130 + arm * 19), h2 = hash(seed, i, 140 + arm * 19), h3 = hash(seed, i, 150 + arm * 19);
                    float a = arm * 3.1415927F + s * 7.6F + t * 0.45F + (h1 - 0.5F) * 0.5F;
                    float rad = (6.0F + 17.0F * s) * stemAppear * (0.6F + 0.5F * h2);
                    double px = bx + Mth.cos(a) * rad;
                    double pz = bz + Mth.sin(a) * rad;
                    double py = by + 3.0F + s * stemTop * stemAppear + (h3 - 0.5F) * 5.0F;
                    float r = (8.0F + 10.0F * s) * (0.7F + 0.55F * h3);
                    int col = mix(0x7A3BD0, 0x34457A, Mth.clamp(s * 0.9F + t / 13.0F, 0.0F, 1.0F));
                    col = mix(col, 0x6B2FC4, (1.0F - s) * 0.35F);
                    int alpha = (int) (fadeOut * (72.0F + 62.0F * h2) * stemAppear);
                    puff(pose, vc, cam, rot, px, py, pz, r, col, alpha);
                }
            }
        }

        // Vortex cap and accretion eye.
        if (t > 0.7F) {
            float capAppear = smooth(Mth.clamp((t - 0.7F) / 1.8F, 0.0F, 1.0F));
            if (!glowPass) {
                for (int arm = 0; arm < 2; arm++) {
                    for (int i = 0; i < 36; i++) {
                        float s = (i + 0.5F) / 36.0F;
                        float h1 = hash(seed, i, 160 + arm * 23), h2 = hash(seed, i, 170 + arm * 23), h3 = hash(seed, i, 180 + arm * 23);
                        float ang = arm * 3.1415927F + s * 9.2F + t * 0.16F + (h1 - 0.5F) * 0.35F;
                        float domeK = Mth.clamp(1.0F - s * s, 0.0F, 1.0F);
                        float rad = (5.0F + capR * 0.98F * s) * capAppear * (0.82F + 0.26F * h2);
                        double px = bx + Mth.cos(ang) * rad;
                        double pz = bz + Mth.sin(ang) * rad;
                        double py = by + capY + Math.sqrt(domeK) * capR * 0.26F + (h3 - 0.5F) * 9.0F;
                        float r = (8.0F + 11.0F * (capR / 64.0F)) * (0.68F + 0.6F * h3);
                        int col = mix(mix(0x6B2FC4, 0xC77DFF, h1), mix(0x2B3560, 0x5F78B0, h2), Mth.clamp(s * 0.95F + (t - 1.2F) / 5.0F, 0.0F, 1.0F));
                        int alpha = (int) (fadeOut * (78.0F + 66.0F * h2) * capAppear);
                        puff(pose, vc, cam, rot, px, py, pz, r, col, alpha);
                    }
                }
            }
            float capGlow = (1.0F - Mth.clamp((t - 1.0F) / 4.0F, 0.0F, 1.0F)) * capAppear;
            if (glowPass && capGlow > 0.01F) {
                for (int i = 0; i < 20; i++) {
                    float h1 = hash(seed, i, 190), h2 = hash(seed, i, 191);
                    float ang = i * 0.46F + t * 0.9F * (i % 2 == 0 ? 1.0F : -1.0F) + h1 * 0.4F;
                    float rad = (0.14F + 0.44F * ((i % 9) / 8.0F)) * capR * capAppear * (0.85F + 0.25F * h2);
                    double px = bx + Mth.cos(ang) * rad;
                    double pz = bz + Mth.sin(ang) * rad;
                    double py = by + capY - 2.0F - rad * 0.10F + (h1 - 0.5F) * 3.0F;
                    int col = i % 4 == 0 ? 0xFFFFFF : (i % 4 == 1 ? 0xF2C4FF : (i % 4 == 2 ? 0xD98CFF : 0xBE5CFF));
                    int alpha = (int) (160.0F * capGlow * (0.65F + 0.35F * h2));
                    puff(pose, vc, cam, rot, px, py, pz, 12.0F + 9.0F * h1, col, alpha);
                }
            }
        }

        // Plasma sparks along the arms (glow).
        if (glowPass && t > 0.35F && t < 9.5F) {
            float sparkFade = fadeOut * (1.0F - Mth.clamp((t - 7.2F) / 2.3F, 0.0F, 1.0F));
            for (int i = 0; i < 34; i++) {
                float h1 = hash(seed, i, 201), h2 = hash(seed, i, 202), h3 = hash(seed, i, 203);
                float s = (h1 + (t * 0.09F) * (0.6F + 0.6F * h2)) % 1.0F;
                int arm = i & 1;
                float ang = arm * 3.1415927F + s * 8.0F + t * 0.42F + (h3 - 0.5F) * 0.6F;
                float rad = (6.0F + 30.0F * s) * (0.5F + 0.7F * h2);
                double px = bx + Mth.cos(ang) * rad;
                double pz = bz + Mth.sin(ang) * rad;
                double py = by + 4.0F + s * (capY - 8.0F) + (h3 - 0.5F) * 8.0F;
                int col = h3 > 0.7F ? 0xFFFFFF : (h3 > 0.35F ? 0xE2C4FF : 0xD98CFF);
                int alpha = (int) (sparkFade * (110.0F + 110.0F * h2) * (1.0F - 0.5F * s));
                puff(pose, vc, cam, rot, px, py, pz, 2.4F + 4.6F * h3, col, alpha);
            }
        }

        // Ground stardust ring (smoke).
        float ringLife = 1.0F - Mth.clamp((t - 1.8F) / 6.5F, 0.0F, 1.0F);
        if (!glowPass && t > 0.15F && ringLife > 0.01F) {
            float ringT = smooth(Mth.clamp((t - 0.15F) / 4.0F, 0.0F, 1.0F));
            float ringR = 10.0F + 102.0F * ringT;
            for (int i = 0; i < 32; i++) {
                float h1 = hash(seed, i, 211), h2 = hash(seed, i, 212), h3 = hash(seed, i, 213);
                float a = i * 2.3999632F + (h1 - 0.5F) * 0.3F + t * 0.05F;
                float rr = ringR + (h2 - 0.5F) * 12.0F;
                double px = bx + Mth.cos(a) * rr;
                double pz = bz + Mth.sin(a) * rr;
                double py = by + 2.0F + h3 * 7.0F;
                float r = (9.0F + 9.0F * ringT) * (0.65F + 0.6F * h2);
                int col = mix(0x34457A, 0x7A90C8, h1);
                int alpha = (int) (ringLife * (50.0F + 60.0F * h2));
                puff(pose, vc, cam, rot, px, py, pz, r, col, alpha);
            }
        }

        // Staggered concentric shockwaves (glow).
        if (glowPass && t > 0.10F && t < 3.0F) {
            int seg = 36;
            for (int ring = 0; ring < 3; ring++) {
                float rt = (t - 0.10F - ring * 0.13F) / 2.15F;
                if (rt <= 0.0F || rt >= 1.0F) {
                    continue;
                }
                float sr = 8.0F + (112.0F - ring * 6.0F) * smooth(rt);
                float aFade = (1.0F - rt) * (1.0F - rt) * (1.0F - ring * 0.14F);
                int col = ring % 2 == 0 ? 0xF2FBFF : 0xB9E6FF;
                float pr = Math.max(2.4F, 3.4F + 2.6F * (1.0F - rt) - ring * 0.3F);
                for (int i = 0; i < seg; i++) {
                    float a = (float) (Math.PI * 2.0 * i / seg) + ring * 0.37F;
                    double px = bx + Mth.cos(a) * sr;
                    double pz = bz + Mth.sin(a) * sr;
                    int segAlpha = (int) Mth.clamp(aFade * (95.0F + 55.0F * (1.0F - rt)), 0.0F, 235.0F);
                    puff(pose, vc, cam, rot, px, by + 1.2F + ring * 0.4F, pz, pr, col, segAlpha);
                }
            }
        }
    }

    private static void puff(PoseStack pose, VertexConsumer vc, Vec3 cam, Quaternionf rot,
                             double worldX, double worldY, double worldZ, float radius, int rgb, int alpha) {
        if (alpha <= 0 || radius <= 0.0F) {
            return;
        }
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        int a = Mth.clamp(alpha, 0, 255);
        long h = Double.doubleToLongBits(worldX) * 0x9E3779B97F4A7C15L
                ^ Double.doubleToLongBits(worldY) * 0xC2B2AE3D27D4EB4FL
                ^ Double.doubleToLongBits(worldZ) * 0x94D049BB133111EBL
                ^ ((long) rgb) * 0xBF58476D1CE4E5B9L ^ ((long) a << 17);
        h ^= (h >>> 33);
        h *= 0xFF51AFD7ED558CCDL;
        h ^= (h >>> 33);
        int tile = (int) Math.floorMod(h, 16L);
        float ang = ((h >>> 11) & 1023L) / 1024.0F * 6.2831855F;
        float ca = Mth.cos(ang), sa = Mth.sin(ang);
        float ts = 0.25F;
        float u0 = (tile & 3) * ts, v0 = ((tile >> 2) & 3) * ts;
        float[] cx = {-1.0F, 1.0F, 1.0F, -1.0F};
        float[] cy = {-1.0F, -1.0F, 1.0F, 1.0F};
        float[] uu = {u0, u0 + ts, u0 + ts, u0};
        float[] vv = {v0 + ts, v0 + ts, v0, v0};
        // Flipbook layout: vNew = (frame + vOld) / 8.
        int frame = (int) ((System.currentTimeMillis() / 100L) % 8L);
        pose.pushPose();
        pose.translate(worldX - cam.x, worldY - cam.y, worldZ - cam.z);
        pose.mulPose(rot);
        Matrix4f m = pose.last().pose();
        for (int i = 0; i < 4; i++) {
            float lx = cx[i] * radius, ly = cy[i] * radius;
            float rx = lx * ca - ly * sa;
            float ry = lx * sa + ly * ca;
            float vNew = (frame + vv[i]) / 8.0F;
            vc.addVertex(m, rx, ry, 0.0F).setColor(r, g, b, a).setUv(uu[i], vNew)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
        }
        pose.popPose();
    }

    private static int mix(int a, int b, float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    private static float hash(long seed, int i, int salt) {
        long z = seed + i * 0x9E3779B97F4A7C15L + salt * 0xC2B2AE3D27D4EB4FL;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return (z >>> 40) / (float) (1 << 24);
    }
}
