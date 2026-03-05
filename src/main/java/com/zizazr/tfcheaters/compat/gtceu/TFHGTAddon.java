package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.zizazr.tfcheaters.TFCHeaters;
import net.minecraft.data.recipes.FinishedRecipe;

import java.util.function.Consumer;

import static com.zizazr.tfcheaters.compat.gtceu.GTIntegration.REGISTRATE;

@GTAddon
public class TFHGTAddon implements IGTAddon {


    @Override
    public GTRegistrate getRegistrate() {
        return REGISTRATE;
    }

    @Override
    public void initializeAddon() {
    }


    @Override
    public String addonModId() {
        return TFCHeaters.MODID;
    }

    @Override
    public void addRecipes(Consumer<FinishedRecipe> provider) {
        GTRecipes.init(provider);
    }
}

