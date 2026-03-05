package com.zizazr.tfcheaters.codegen;

import com.zizazr.tfcheaters.TFCHeaters;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.ingredients.TFCIngredients;
import net.dries007.tfc.util.Metal;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.Tags;

import java.util.function.Consumer;

public class TFHRecipes extends RecipeProvider {


    public TFHRecipes(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> provider) {
        System.out.println("HEATER_BLOCK: " + TFCHeaters.HEATER_BLOCK.get());
        System.out.println("SHEET: " + TFCItems.METAL_ITEMS.get(Metal.Default.BRONZE).get(Metal.ItemType.SHEET).get().asItem());
        System.out.println("ROD: " + TFCItems.METAL_ITEMS.get(Metal.Default.BRONZE).get(Metal.ItemType.ROD).get().asItem());
        System.out.println("CRUCIBLE: " + TFCBlocks.CRUCIBLE.get().asItem());

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFCHeaters.HEATER_BLOCK.get().asItem())
                .pattern("RSR")
                .pattern("SCS")
                .pattern("RSR")
                .define('S',  TFCItems.METAL_ITEMS.get(Metal.Default.BRONZE).get(Metal.ItemType.SHEET).get().asItem())
                .define('R', TFCItems.METAL_ITEMS.get(Metal.Default.BRONZE).get(Metal.ItemType.ROD).get().asItem())
                .define('C', TFCBlocks.CRUCIBLE.get().asItem())
                .unlockedBy("has_crucible", has(TFCBlocks.CRUCIBLE.get().asItem()))
                .save(provider);
    }
}
