package com.zizazr.tfcheaters.codegen;

import com.zizazr.tfcheaters.TFCHeaters;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

public class TFCHeatersBlockLootTables extends BlockLootSubProvider {

    protected TFCHeatersBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        this.dropSelf(TFCHeaters.HEATER_BLOCK.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return TFCHeaters.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
