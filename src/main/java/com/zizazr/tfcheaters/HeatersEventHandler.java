package com.zizazr.tfcheaters;

import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import net.dries007.tfc.util.events.StartFireEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TFCHeaters.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HeatersEventHandler {

    @SubscribeEvent
    public static void onStartFire(StartFireEvent event) {
        BlockState state = event.getState();
        Level level = event.getLevel();
        if (level.getBlockEntity(event.getPos()) instanceof HeaterBlockEntity heater) {
            if (heater.canFireStart()) {
                level.setBlock(event.getPos(), state.setValue(HeaterBlock.ENABLED, true), 3);
                level.playSound(null, event.getPos(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
                heater.markForSync();
                heater.resetCounter();
            }
            event.setCanceled(true);
        }
    }
}
