package com.zizazr.tfcheaters.compat;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.lumintorious.tfcambiental.modifier.TempModifier;
import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

public class HeaterTempProviders {

    public static Optional<TempModifier> handleHeater(Player player, BlockEntity entity) {
        if (entity instanceof HeaterBlockEntity heater) {
            float heat = heater.getCurrentHeat();
            if (heater.getBlockState().getValue(HeaterBlock.ENABLED) && heat > 0.1f) {

                return Optional.of(new TempModifier("heater", heat, 1.0f));
            }
        }
        if (MetaMachine.getMachine(entity.getLevel(), entity.getBlockPos())
                instanceof ElectricHeaterMachine heaterMachine) {
            return Optional.of(new TempModifier("heater",
                    heaterMachine.getCurrentHeat(),
                    (float) ElectricHeaterMachine.RANGE(heaterMachine.getTier()) / 8));
        }

        return Optional.empty();
    }
}
