package com.superbia.integration.projecte.emc;

import com.superbia.api.SuperbiaRecipes;
import com.superbia.integration.IntegrationConfig;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.mapper.recipe.INSSFakeGroupManager;
import moze_intel.projecte.api.mapper.recipe.IRecipeTypeMapper;
import moze_intel.projecte.api.mapper.recipe.RecipeTypeMapper;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Lets ProjectE's recipe mapping understand {@code superbia:pride_crafting_table} recipes,
 * so every item made in the Superbia crafting table gets EMC derived from its ingredients
 * by ProjectE's normal calculation instead of hard-coded values.
 *
 * <p>Discovered by ProjectE's {@code AnnotationHelper.getRecipeTypeMappers()} through the
 * {@link RecipeTypeMapper} annotation (public class + public no-arg constructor).</p>
 */
@RecipeTypeMapper(requiredMods = {"superbia"})
public class PrideCraftingRecipeTypeMapper implements IRecipeTypeMapper {
    @Override
    public boolean canHandle(RecipeType<?> recipeType) {
        return recipeType == SuperbiaRecipes.prideCraftingTableType();
    }

    @Override
    public boolean handleRecipe(IMappingCollector<NormalizedSimpleStack, Long> mapper,
                                RecipeHolder<?> recipeHolder,
                                RegistryAccess registryAccess,
                                INSSFakeGroupManager fakeGroupManager) {
        if (!IntegrationConfig.projecteEnabled() || !IntegrationConfig.projecteEmcValues()) {
            return false;
        }
        Recipe<?> recipe = recipeHolder.value();
        if (recipe == null) {
            return false;
        }
        ItemStack result = recipe.getResultItem(registryAccess);
        if (result.isEmpty()) {
            return false;
        }
        Object2IntMap<NormalizedSimpleStack> inputs = new Object2IntOpenHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            ItemStack[] matches = ingredient.getItems();
            if (matches.length == 0) {
                // Empty tag/ingredient: handled, but cannot map this recipe right now.
                return true;
            }
            if (matches.length == 1) {
                ItemStack match = matches[0];
                if (match.isEmpty()) {
                    return false;
                }
                addIngredient(inputs, match);
                continue;
            }
            List<ItemStack> stacks = new ArrayList<>(matches.length);
            for (ItemStack match : matches) {
                if (!match.isEmpty()) {
                    stacks.add(match);
                }
            }
            if (stacks.isEmpty()) {
                return true;
            }
            if (stacks.size() == 1) {
                addIngredient(inputs, stacks.getFirst());
                continue;
            }
            // Tag ingredient with several options: use ProjectE's fake group (same approach
            // as its vanilla recipe mapper) so the cheapest matching item defines the EMC.
            Object2IntMap<NormalizedSimpleStack> rawMatches = new Object2IntOpenHashMap<>(stacks.size());
            for (ItemStack stack : stacks) {
                rawMatches.put(NSSItem.createItem(stack), 1);
            }
            INSSFakeGroupManager.FakeGroupData group =
                    fakeGroupManager.getOrCreateFakeGroupDirect(rawMatches, true, true);
            NormalizedSimpleStack dummy = group.dummy();
            inputs.mergeInt(dummy, 1, Integer::sum);
            if (group.created()) {
                for (ItemStack stack : stacks) {
                    Object2IntMap<NormalizedSimpleStack> groupInputs = new Object2IntArrayMap<>(2);
                    addIngredient(groupInputs, stack);
                    mapper.addConversion(1, dummy, groupInputs);
                }
            }
        }
        mapper.addConversion(result.getCount(), NSSItem.createItem(result), inputs);
        return true;
    }

    private static void addIngredient(Object2IntMap<NormalizedSimpleStack> inputs, ItemStack stack) {
        Item item = stack.getItem();
        if (item.hasCraftingRemainingItem(stack)) {
            ItemStack remainder = item.getCraftingRemainingItem(stack);
            if (!remainder.isEmpty()) {
                inputs.mergeInt(NSSItem.createItem(remainder), -1, Integer::sum);
            }
        }
        inputs.mergeInt(NSSItem.createItem(stack), 1, Integer::sum);
    }

    @Override
    public String getName() {
        return "superbia-pride-crafting-table";
    }

    @Override
    public String getTranslationKey() {
        return "superbia_integration.mapping.pride_crafting_recipe_type_mapper";
    }

    @Override
    public String getDescription() {
        return "Maps superbia:pride_crafting_table recipes so their results get EMC from ingredients.";
    }
}
