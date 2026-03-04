package com.zizazr.tfcheaters.codegen;

import com.zizazr.tfcheaters.TFCHeaters;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class TFCHeatersBlockTags extends BlockTagsProvider {
    public TFCHeatersBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, TFCHeaters.MODID, existingFileHelper);
    }

    public static final TagKey<Block> WRENCH_PICKUP = BlockTags.create(ResourceLocation.fromNamespaceAndPath("create", "wrench_pickup"));

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(TFCHeaters.HEATER_BLOCK.get());
        this.tag(WRENCH_PICKUP)
                .add(TFCHeaters.HEATER_BLOCK.get());
    }
}
