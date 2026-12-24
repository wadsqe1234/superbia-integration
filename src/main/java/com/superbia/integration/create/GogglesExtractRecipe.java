package com.superbia.integration.create;

import com.mojang.serialization.MapCodec;
import com.superbia.api.SuperbiaItems;
import com.superbia.integration.SuperbiaIntegration;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Crafting table recipe: an artificial bedrock helmet with Engineer's Goggles installed,
 * placed alone in the crafting grid, yields the plain helmet and returns the goggles item
 * to the grid (via {@link #getRemainingItems(CraftingInput)}).
 */
public class GogglesExtractRecipe implements CraftingRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SuperbiaIntegration.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GogglesExtractRecipe>> SERIALIZER =
            SERIALIZERS.register("goggles_extract", Serializer::new);

    GogglesExtractRecipe() {
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack installed = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (!installed.isEmpty()) {
                return false;
            }
            installed = stack;
        }
        return !installed.isEmpty() && CreateGoggles.isInstalled(installed);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (ItemStack stack : input.items()) {
            if (CreateGoggles.isInstalled(stack)) {
                // Copy the input helmet stack so enchantments, damage, name, ... stay intact,
                // then remove only the goggles component.
                ItemStack result = stack.copy();
                result.setCount(1);
                result.remove(CreateGoggles.GOGGLES_INSTALLED.get());
                return result;
            }
        }
        return new ItemStack(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return new ItemStack(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        Item goggles = BuiltInRegistries.ITEM.get(CreateGoggles.GOGGLES_ID);
        if (goggles == null) {
            return remaining;
        }
        for (int i = 0; i < input.size(); i++) {
            if (CreateGoggles.isInstalled(input.getItem(i))) {
                remaining.set(i, new ItemStack(goggles));
                break;
            }
        }
        return remaining;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.EQUIPMENT;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<GogglesExtractRecipe> {
        private static final MapCodec<GogglesExtractRecipe> CODEC = MapCodec.unit(GogglesExtractRecipe::new);
        private static final StreamCodec<RegistryFriendlyByteBuf, GogglesExtractRecipe> STREAM_CODEC =
                StreamCodec.of(
                        (RegistryFriendlyByteBuf buf, GogglesExtractRecipe recipe) -> { },
                        buf -> new GogglesExtractRecipe());

        @Override
        public MapCodec<GogglesExtractRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GogglesExtractRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
