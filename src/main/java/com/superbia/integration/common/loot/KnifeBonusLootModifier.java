package com.superbia.integration.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import java.util.Optional;

/** Adds a configurable stack of an item under loot conditions; missing items are ignored. */
public final class KnifeBonusLootModifier extends LootModifier {
    public static final MapCodec<KnifeBonusLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).and(instance.group(
                    Codec.STRING.fieldOf("item").forGetter(modifier -> modifier.itemId),
                    Codec.INT.optionalFieldOf("count", 1).forGetter(modifier -> modifier.count),
                    Codec.STRING.optionalFieldOf("trigger_item").forGetter(modifier -> modifier.triggerItem)
            )).apply(instance, KnifeBonusLootModifier::new));

    private final String itemId;
    private final int count;
    private final Optional<String> triggerItem;

    public KnifeBonusLootModifier(LootItemCondition[] conditions, String itemId, int count, Optional<String> triggerItem) {
        super(conditions);
        this.itemId = itemId;
        this.count = count;
        this.triggerItem = triggerItem;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        Item item = id == null ? null : BuiltInRegistries.ITEM.get(id);
        if (item == null || item == Items.AIR || count <= 0) {
            return generatedLoot;
        }
        if (triggerItem.isPresent()) {
            ResourceLocation triggerId = ResourceLocation.tryParse(triggerItem.get());
            Item trigger = triggerId == null ? null : BuiltInRegistries.ITEM.get(triggerId);
            if (trigger == null || trigger == Items.AIR) {
                return generatedLoot;
            }
            boolean triggered = false;
            for (ItemStack existing : generatedLoot) {
                if (existing.is(trigger)) {
                    triggered = true;
                    break;
                }
            }
            if (!triggered) {
                return generatedLoot;
            }
        }
        int maxStack = Math.max(1, new ItemStack(item).getMaxStackSize());
        for (int remaining = count; remaining > 0; remaining -= maxStack) {
            generatedLoot.add(new ItemStack(item, Math.min(maxStack, remaining)));
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
