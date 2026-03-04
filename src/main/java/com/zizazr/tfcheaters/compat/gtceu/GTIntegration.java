package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.zizazr.tfcheaters.TFCHeaters;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public class GTIntegration {

    public static final GTRegistrate REGISTRATE = GTRegistrate.create(TFCHeaters.MODID);

    public static void init(IEventBus modEventBus) {
        REGISTRATE.registerEventListeners(modEventBus);
        modEventBus.addGenericListener(MachineDefinition.class, GTIntegration::registerMachines);


        GTNetwork.register(GTHeaterTargetTempChangePacket.class, GTHeaterTargetTempChangePacket::new, net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER);
    }

    public static void registerMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        TFCHeatersMachines.init();
    }

    public static void addItemsToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == TFCHeaters.HEATER_TAB.getKey()) {
            for (MachineDefinition machine : TFCHeatersMachines.ELECTRIC_HEATER) {
                if (machine == null) continue;
                event.accept(machine.asStack());
            }
        }
    }


}
