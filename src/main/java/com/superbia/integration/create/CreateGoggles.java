package com.superbia.integration.create;

import com.mojang.serialization.Codec;
import com.superbia.api.SuperbiaItems;
import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.SuperbiaIntegration;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Engineer's Goggles compatibility for the two Superbia helmets.
 *
 * <p>Data that must exist even without Create loaded (the stack component and the
 * extraction recipe serializer) is registered through {@link #registerData(IEventBus)}.
 * The Create-only hook (adding the wearing predicate to Create's {@code GogglesItem}) is
 * called from {@code CreateIntegration} only when Create is present and supported.</p>
 */
public final class CreateGoggles {
    /** Create's Engineer's Goggles item id. */
    public static final ResourceLocation GOGGLES_ID =
            ResourceLocation.fromNamespaceAndPath("create", "goggles");

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, SuperbiaIntegration.MODID);

    /** Present (and true) on an artificial bedrock helmet that has Engineer's Goggles installed. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> GOGGLES_INSTALLED =
            COMPONENTS.register("goggles_installed", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    private CreateGoggles() {
    }

    public static void registerData(IEventBus modBus) {
        COMPONENTS.register(modBus);
        GogglesInstallRecipe.register(modBus);
        GogglesExtractRecipe.register(modBus);
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, CreateGoggles::onTooltip);
    }

    /** True when the stack is an artificial bedrock helmet with goggles installed. */
    public static boolean isInstalled(ItemStack stack) {
        return stack.is(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get())
                && Boolean.TRUE.equals(stack.get(GOGGLES_INSTALLED.get()));
    }

    /**
     * Goggles wearing check for Create's {@code GogglesItem.addIsWearingPredicate}: the
     * Superbia helmet always counts, the artificial bedrock helmet only once goggles are
     * installed.
     */
    public static boolean hasGoggles(Player player) {
        if (!IntegrationConfig.createEnabled()) {
            return false;
        }
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        return head.is(SuperbiaItems.SUPERBIA_HELMET.get()) || isInstalled(head);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        if (!IntegrationConfig.createEnabled() || !isInstalled(event.getItemStack())) {
            return;
        }
        Item goggles = BuiltInRegistries.ITEM.get(GOGGLES_ID);
        if (goggles == null) {
            return;
        }
        // Use Create's own item name translation (no locally invented translation).
        Component line = Component.translatable(goggles.getDescriptionId()).withStyle(ChatFormatting.GOLD);
        List<Component> tooltip = event.getToolTip();
        tooltip.add(Math.min(1, tooltip.size()), line);
    }
}
