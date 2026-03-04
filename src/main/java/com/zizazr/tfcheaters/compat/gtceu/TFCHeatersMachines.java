package com.zizazr.tfcheaters.compat.gtceu;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine;
import net.minecraft.network.chat.Component;

import static com.zizazr.tfcheaters.compat.gtceu.GTIntegration.REGISTRATE;

public class TFCHeatersMachines {

    public static final MachineDefinition[] ELECTRIC_HEATER = GTMachineUtils.registerTieredMachines(REGISTRATE, "electric_heater",
            ElectricHeaterMachine::new,
            (tier, builder) -> builder
                    .langValue("%s Electric Heater %s".formatted(GTValues.VLVH[tier], GTValues.VLVT[tier]))
                    .tooltips(
                            Component.translatable("tooltip.tfcheaters.heat_range", ElectricHeaterMachine.RANGE(tier)),
                            Component.translatable("gtceu.universal.tooltip.voltage_in",
                                    FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]),
                            Component.translatable("gtceu.universal.tooltip.energy_storage_capacity",
                                    FormattingUtil.formatNumbers(GTValues.V[tier] * 64))
                            )
                    .workableTieredHullModel(GTCEu.id("block/machines/macerator"))
                    .register()
            ,GTValues.LV, GTValues.MV, GTValues.HV, GTValues.EV);


    public static void init() {}
}
