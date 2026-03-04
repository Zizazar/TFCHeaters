package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.zizazr.tfcheaters.TFCHeaters;

import static com.zizazr.tfcheaters.compat.gtceu.GTIntegration.REGISTRATE;

@GTAddon
public class TFCHeatersGTAddon implements IGTAddon {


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
}

