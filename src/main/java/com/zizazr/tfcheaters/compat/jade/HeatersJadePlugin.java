package com.zizazr.tfcheaters.compat.jade;

import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import com.zizazr.tfcheaters.compat.gtceu.machines.ElectricHeaterMachine;
import com.zizazr.tfcheaters.compat.jade.components.HeaterComponentProvider;
import com.zizazr.tfcheaters.compat.jade.data.ElectricHeaterDataProvider;
import com.zizazr.tfcheaters.compat.jade.data.HeaterDataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class HeatersJadePlugin implements IWailaPlugin {

    @SuppressWarnings("removal")
    public static final ResourceLocation HEATER_DATA = new ResourceLocation(TFCHeaters.MODID, "heater_data");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(HeaterDataProvider.INSTANCE, HeaterBlockEntity.class);
        registration.registerBlockDataProvider(new ElectricHeaterDataProvider(), BlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {

        registration.registerBlockComponent(HeaterComponentProvider.INSTANCE, HeaterBlock.class);
        registration.registerBlockComponent(new ElectricHeaterDataProvider(), Block.class);
    }
}