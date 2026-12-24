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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Crafting table recipe: an artificial bedrock helmet (without goggles) plus Create's
 * Engineer's Goggles (shapeless) -> the same helmet stack with the goggles component added.
 * All other components of the helmet (enchantments, damage, custom name, ...) are copied
 * from the input stack, so installing the goggles never resets them.
 */
public class GogglesInstallRecipe implements CraftingRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, SuperbiaIntegration.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GogglesInstallRecipe>> SERIALIZER =
            SERIALIZERS.register("goggles_install", Serializer::new);

    GogglesInstallRecipe() {
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        Item goggles = BuiltInRegistries.ITEM.get(CreateGoggles.GOGGLES_ID);
        if (goggles == null) {
            return false;
        }
        ItemStack helmet = ItemStack.EMPTY;
        boolean hasGoggles = false;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get()) && !CreateGoggles.isInstalled(stack)) {
                if (!helmet.isEmpty()) {
                    return false;
                }
                helmet = stack;
            } else if (stack.is(goggles)) {
                if (hasGoggles) {
                    return false;
                }
                hasGoggles = true;
            } else {
                return false;
            }
        }
        return !helmet.isEmpty() && hasGoggles;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (ItemStack stack : input.items()) {
            if (stack.is(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get()) && !CreateGoggles.isInstalled(stack)) {
                // Copy the input helmet stack so all components (enchantments, damage, name,
                // attribute modifiers, ...) stay intact; then mark the goggles installed.
                ItemStack result = stack.copy();
                result.setCount(1);
                result.set(CreateGoggles.GOGGLES_INSTALLED.get(), true);
                return result;
            }
        }
        return new ItemStack(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get());
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.of(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get()));
        Item goggles = BuiltInRegistries.ITEM.get(CreateGoggles.GOGGLES_ID);
        if (goggles != null) {
            list.add(Ingredient.of(goggles));
        }
        return list;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return new ItemStack(SuperbiaItems.ARTIFICIAL_BEDROCK_HELMET.get());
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

    public static class Serializer implements RecipeSerializer<GogglesInstallRecipe> {
        private static final MapCodec<GogglesInstallRecipe> CODEC = MapCodec.unit(GogglesInstallRecipe::new);
        private static final StreamCodec<RegistryFriendlyByteBuf, GogglesInstallRecipe> STREAM_CODEC =
                StreamCodec.of(
                        (RegistryFriendlyByteBuf buf, GogglesInstallRecipe recipe) -> { },
                        buf -> new GogglesInstallRecipe());

        @Override
        public MapCodec<GogglesInstallRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, GogglesInstallRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
