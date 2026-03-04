package com.zizazr.tfcheaters.compat.jade.data;

import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import com.zizazr.tfcheaters.compat.jade.HeatersJadePlugin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum HeaterDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;


    @Override
    public ResourceLocation getUid() {
        return HeatersJadePlugin.HEATER_DATA;
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor blockAccessor) {
        if (blockAccessor.getBlockEntity() instanceof HeaterBlockEntity heater) {
            tag.putLong("Remaining", heater.getTimeRemaining());
            tag.putLong("BurnTime", heater.getFuelBurnTime());
            tag.putFloat("Heat", heater.getCurrentHeat());
        }
    }
}