package net.pedroksl.ae2addonlib.util;

import java.util.function.Consumer;

import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModInfo;

/**
 * Interface that adds helper methods for an enumeration of integration mods.
 */
public interface AddonEnum {

    /**
     * Reads the entry's mod id.
     * @return The entry's mod id
     */
    String getModId();

    /**
     * Reads the entry's mod name.
     * @return The entry's mod name.
     */
    String getModName();

    /**
     * Helper method to check if an integrated mod is loaded
     * @return If the requested mod is loaded or not.
     */
    default boolean isLoaded() {
        return ModList.get() != null
                ? ModList.get().isLoaded(getModId())
                : LoadingModList.get().getMods().stream().map(ModInfo::getModId).anyMatch(getModId()::equals);
    }

    /**
     * Helper method to create a recipe that is conditional to a certain mod being loaded.
     * Used for most processing recipes with a custom build/save step.
     * @param output The recipe output of the conditional recipe.
     * @param recipe The recipe builder for the recipe.
     * @param id The resource location of the recipe.
     */
    default void conditionalRecipe(RecipeOutput output, Consumer<RecipeOutput> recipe, ResourceLocation id) {
        recipe.accept(output.withConditions(new ModLoadedCondition(getModId())));
    }

    /**
     * Helper method to create a recipe that is conditional to a certain mod being loaded.
     * Used for regular crafting recipes or processing recipes whose recipe builder extends {@link RecipeBuilder}.
     * @param output The recipe output of the conditional recipe.
     * @param recipe The recipe builder for the recipe.
     * @param id The resource location of the recipe.
     */
    default void conditionalRecipe(RecipeOutput output, RecipeBuilder recipe, ResourceLocation id) {
        recipe.save(output.withConditions(new ModLoadedCondition(getModId())), id);
    }

    /**
     * Helper method to create a recipe that is conditional to a certain mod not being loaded
     * @param output The recipe output of the conditional recipe.
     * @param recipe The recipe builder for the recipe.
     * @param id The resource location of the recipe.
     */
    default void notConditionalRecipe(RecipeOutput output, RecipeBuilder recipe, ResourceLocation id) {
        recipe.save(output.withConditions(new NotCondition(new ModLoadedCondition(getModId()))), id);
    }
}
