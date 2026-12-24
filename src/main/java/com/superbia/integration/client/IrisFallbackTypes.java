package com.superbia.integration.client;

import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Baked fallback textures and their vanilla render types. */
public final class IrisFallbackTypes {
    private IrisFallbackTypes() {}

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath("superbia_integration", path);
    }

    public static final ResourceLocation SMOKE_TEX = tex("textures/iris_fallback/nuke_smoke_flipbook.png");
    public static final ResourceLocation GLOW_TEX = tex("textures/iris_fallback/nuke_glow_flipbook.png");
    public static final ResourceLocation SHIELD_TEX = tex("textures/iris_fallback/shield_surface_flipbook.png");
    public static final ResourceLocation WINGS_TEX = tex("textures/iris_fallback/wings_fallback.png");
    public static final ResourceLocation ARMOR_OUTER_TEX = tex("textures/iris_fallback/cosmic/armor/star_cells_outer.png");
    public static final ResourceLocation ARMOR_INNER_TEX = tex("textures/iris_fallback/cosmic/armor/star_cells_inner.png");

    /** Smoke flipbook: alpha-blended, tinted by vertex color. */
    public static final RenderType SMOKE_TYPE = RenderType.entityTranslucent(SMOKE_TEX);
    /** Glow flipbook: emissive translucent, tinted by vertex color. */
    public static final RenderType GLOW_TYPE = RenderType.entityTranslucentEmissive(GLOW_TEX);
    /** Shield surface: plain entityTranslucent, avoiding MakeUp's emissive bloom. */
    public static final RenderType SHIELD_TYPE = RenderType.entityTranslucent(SHIELD_TEX);
    public static final RenderType ARMOR_OUTER_TYPE = RenderType.entityTranslucentEmissive(ARMOR_OUTER_TEX);
    public static final RenderType ARMOR_INNER_TYPE = RenderType.entityTranslucentEmissive(ARMOR_INNER_TEX);
    public static final RenderType WINGS_TYPE = RenderType.entityTranslucentEmissive(WINGS_TEX);

    /** Item star overlay: 48 frames at 50 ms, or 16 frames at 200 ms for armor icons. */
    public record Overlay(RenderType type, int frames, long frameMs) {}

    private static final Map<String, Overlay> ITEM_OVERLAYS = new HashMap<>();

    private static void tool(String key) {
        ResourceLocation rl = tex("textures/iris_fallback/legacy/item/superbia_" + key + "_stars.png");
        ITEM_OVERLAYS.put(key, new Overlay(RenderType.entityTranslucent(rl), 48, 50L));
    }

    static {
        for (String k : new String[]{"sword", "pickaxe", "axe", "shovel", "hoe", "ingot", "nugget", "bow"}) tool(k);
        for (String k : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
            ResourceLocation rl = tex("textures/iris_fallback/legacy/item/superbia_" + k + "_stars.png");
            ITEM_OVERLAYS.put(k, new Overlay(RenderType.entityTranslucent(rl), 16, 200L));
        }
    }

    public static Overlay itemOverlay(String key) {
        return ITEM_OVERLAYS.get(key);
    }

    /** Legacy 16-frame star veil at 200 ms, shared by the full-set veil and first-person arms. */
    private static final RenderType[] ARMOR_STARS = new RenderType[16];

    static {
        for (int i = 0; i < 16; i++) {
            ResourceLocation rl = tex(String.format("textures/iris_fallback/legacy/armor/superbia_stars_%02d.png", i));
            ARMOR_STARS[i] = RenderType.entityTranslucentEmissive(rl);
        }
    }

    public static int armorStarFrame() {
        return (int) ((Util.getMillis() / 200L) % 16L);
    }

    public static RenderType currentArmorStarType() {
        return ARMOR_STARS[armorStarFrame()];
    }

    public static int frame() {
        return (int) ((System.currentTimeMillis() / 100L) % 8L);
    }
}
