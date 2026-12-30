package com.superbia.integration.client;

import com.superbia.integration.SuperbiaIntegration;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Custom tooltips for the knives added by this add-on: the red name, rainbow "massive attack damage"
 * line and the grey italic description of the Blade of Reality Collapse, plus the core-style grey
 * italic description ("Durable, reliable.") of the Artificial Bedrock Knife.
 */
@EventBusSubscriber(modid = SuperbiaIntegration.MODID, value = Dist.CLIENT)
public final class KnifeTooltip {
    private static final ResourceLocation KNIFE_ID =
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "superbia_knife");
    private static final ResourceLocation BEDROCK_KNIFE_ID =
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "artificial_bedrock_knife");
    private static final int NAME_RED = 0xFF5555;
    private static final long PERIOD = 2400L;

    private KnifeTooltip() {
    }

    private static int rainbowHue(float offset) {
        float t = ((System.currentTimeMillis() % PERIOD) / (float) PERIOD + offset) % 1.0F;
        return java.awt.Color.HSBtoRGB(t, 0.6F, 1.0F) & 0xFFFFFF;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        var lines = event.getToolTip();
        Item bedrockKnife = BuiltInRegistries.ITEM.get(BEDROCK_KNIFE_ID);
        if (bedrockKnife != null && stack.is(bedrockKnife)) {
            insertDescription(lines, "item.superbia_integration.artificial_bedrock_knife.desc");
            return;
        }
        Item knife = BuiltInRegistries.ITEM.get(KNIFE_ID);
        if (knife == null || !stack.is(knife)) {
            return;
        }
        if (!lines.isEmpty()) {
            lines.set(0, lines.get(0).copy().withStyle(Style.EMPTY.withColor(TextColor.fromRgb(NAME_RED))));
        }
        Style massiveStyle = Style.EMPTY.withColor(TextColor.fromRgb(rainbowHue(0.0F))).withBold(true);
        Style damageStyle = Style.EMPTY.withColor(TextColor.fromRgb(rainbowHue(0.45F)));
        Component damageLine = Component.literal(" ")
                .append(Component.translatable("tooltip.superbia_integration.massive_attack_damage").withStyle(massiveStyle))
                .append(Component.literal(" "))
                .append(Component.translatable("attribute.name.generic.attack_damage").withStyle(damageStyle));
        String damageName = Component.translatable("attribute.name.generic.attack_damage").getString();
        int target = -1;
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).getString().contains(damageName)) {
                target = i;
                break;
            }
        }
        if (target >= 0) {
            lines.set(target, damageLine);
        } else {
            lines.add(damageLine);
        }
        insertDescription(lines, "item.superbia_integration.superbia_knife.desc");
    }

    /** Adds the localized description right after the item name, in the core's grey italic style. */
    private static void insertDescription(List<Component> lines, String key) {
        String translated = Component.translatable(key).getString();
        List<Component> described = new ArrayList<>();
        for (String part : translated.split("\\r?\\n", -1)) {
            described.add(Component.literal(part)
                    .withStyle(ChatFormatting.DARK_GRAY)
                    .withStyle(ChatFormatting.ITALIC));
        }
        lines.addAll(lines.isEmpty() ? 0 : 1, described);
    }
}
