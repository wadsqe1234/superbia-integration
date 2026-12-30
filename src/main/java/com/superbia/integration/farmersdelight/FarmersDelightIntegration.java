package com.superbia.integration.farmersdelight;

import com.superbia.ModTiers;
import com.superbia.integration.common.IntegrationLog;
import com.superbia.integration.SuperbiaIntegration;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.item.KnifeItem;

/** Registers this add-on's Farmer's Delight knives and adds them to Farmer's Delight's creative tab. */
public final class FarmersDelightIntegration {
    public static final ResourceLocation KNIFE_ID =
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "superbia_knife");
    private static final ResourceKey<CreativeModeTab> FD_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath("farmersdelight", "farmersdelight"));

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SuperbiaIntegration.MODID);
    /**
     * Artificial Bedrock Knife: the core's artificial bedrock tier (diamond mining behaviour, 3x diamond
     * durability = 4683, enchantment value 20, repaired with artificial bedrock) on Farmer's Delight's knife.
     * Rarity and fire resistance match the other artificial bedrock tools. Attack damage 8.5 (player base 1
     * + Tiers.DIAMOND attack damage bonus 3.0 + modifier 4.5), attack speed 2.0 (4.0 - 2.0).
     */
    public static final DeferredItem<KnifeItem> ARTIFICIAL_BEDROCK_KNIFE = ITEMS.registerItem("artificial_bedrock_knife",
            properties -> new KnifeItem(ModTiers.ARTIFICIAL_BEDROCK, properties),
            new Item.Properties()
                    .rarity(Rarity.RARE)
                    .fireResistant()
                    .attributes(KnifeItem.createAttributes(ModTiers.ARTIFICIAL_BEDROCK, 4.5F, -2.0F)));

    public static final DeferredItem<KnifeItem> SUPERBIA_KNIFE = ITEMS.registerItem("superbia_knife",
            properties -> new SuperbiaKnifeItem(Tiers.NETHERITE, properties),
            new Item.Properties()
                    .fireResistant()
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                    .component(DataComponents.ITEM_NAME, Component.translatable("item.superbia_integration.superbia_knife")
                            .withStyle(ChatFormatting.RED))
                    .attributes(KnifeItem.createAttributes(Tiers.NETHERITE, 0.5F, -2.0F)));

    private FarmersDelightIntegration() {
    }

    public static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, FarmersDelightIntegration::onBuildContents);
        IntegrationLog.info("farmersdelight integration initialized (knife={})", KNIFE_ID);
    }

    private static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        if (FD_TAB.equals(event.getTabKey())) {
            event.accept(ARTIFICIAL_BEDROCK_KNIFE.get());
            event.accept(SUPERBIA_KNIFE.get());
        }
    }
}
