package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.data.recipe.misc.MetaTileEntityLoader;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.function.Consumer;

public class GTRecipes {
    public static void init(Consumer<FinishedRecipe> provider) {
        MetaTileEntityLoader.registerMachineRecipe(provider, true, TFHMachines.ELECTRIC_HEATER,
                "BIB",
                "CHC",
                "DCD",
                'H', GTCraftingComponents.HULL,
                'B', GTCraftingComponents.CABLE,
                'C', GTCraftingComponents.COIL_HEATING_DOUBLE,
                'D', GTCraftingComponents.PLATE,
                'I', GTCraftingComponents.CIRCUIT
                );
        for (MachineDefinition machine : Arrays.stream(TFHMachines.ELECTRIC_HEATER).toList()) {
            if (machine == null) continue;
            int tier = machine.getTier();
            provider.accept(
                GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(machine.getId())
                        .inputItems(GTCraftingComponents.HULL.get(tier))
                        .inputItems(GTCraftingComponents.CABLE.get(tier), 2)
                        .inputItems(GTCraftingComponents.COIL_HEATING_DOUBLE.get(tier), 3)
                        .inputItems(GTCraftingComponents.CIRCUIT.get(tier))
                        .inputItems(GTCraftingComponents.PLATE.get(tier), 2)
                        .outputItems(machine)
                        .duration(200)
                        .circuitMeta(3)
                        .inputEU(16)
                        .addMaterialInfo(true)
                        .build()
            );
        }
    }
}
