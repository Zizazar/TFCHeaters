package com.zizazr.tfcheaters.compat.jade.data;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.integration.jade.provider.BlockInfoProvider;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import oshi.util.FormatUtil;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine.CONSUMPTION;


public class ElectricHeaterDataProvider extends BlockInfoProvider<ElectricHeaterMachine> {


    public ElectricHeaterDataProvider() {
        super(TFCHeaters.id("electric_heater_data"));
    }

    @Nullable
    @Override
    protected ElectricHeaterMachine getCapability(Level level, BlockPos pos) {
        if (MetaMachine.getMachine(level, pos) instanceof ElectricHeaterMachine heaterMachine) {
            return heaterMachine;
        }
        return null;
    }

    @Override
    protected void write(CompoundTag data, ElectricHeaterMachine capability, BlockAccessor block) {
        if (capability.state == null) return;
        data.putString("state", capability.state.toString());
        data.putFloat("targetHeat", capability.getTargetHeat());
        data.putFloat("heat", capability.getCurrentHeat());
    }

    @Override
    protected void addTooltip(CompoundTag capData, ITooltip tooltip, Player player, BlockAccessor block, BlockEntity blockEntity, IPluginConfig config) {
        assert blockEntity.getLevel() != null;
        if (MetaMachine.getMachine(blockEntity.getLevel(), blockEntity.getBlockPos()) instanceof ElectricHeaterMachine electricHeater)
        {
            if (!capData.contains("state")) return;
            if (player.isShiftKeyDown()) {
                tooltip.add(Component.translatable("gtceu.top.energy_consumption").append(" ")
                        .append(Component.translatable("gtceu.universal.padded_parentheses",
                                (Component.translatable("gtceu.recipe.eu.total",
                                        FormattingUtil.formatNumbers(CONSUMPTION(electricHeater.getTier())))))));
            }
            tooltip.add(ElectricHeaterMachine.getStateText(
                    ElectricHeaterMachine.HeaterState.valueOf(capData.getString("state"))));
            tooltip.add(Component.translatable("tooltip.tfcheaters.heat_temp", String.valueOf(capData.getFloat("heat"))));
        }

    }
}
