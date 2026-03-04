package com.zizazr.tfcheaters.blocks;

import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import net.dries007.tfc.common.TFCTiers;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.LampBlock;
import net.dries007.tfc.common.fluids.FluidHelpers;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.util.events.StartFireEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public class HeaterBlock extends Block implements EntityBlock {

    public static final BooleanProperty ENABLED = BooleanProperty.create("enabled");



    public HeaterBlock() {
        super(BlockBehaviour.Properties.of().randomTicks()
                .lightLevel((state) -> (Boolean)state.getValue(ENABLED) ? 5 : 0)
                .requiresCorrectToolForDrops()
                .strength(2.0F));
        this.registerDefaultState(this.getStateDefinition().any().setValue(ENABLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ENABLED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new HeaterBlockEntity(blockPos, blockState);
    }



    @Override
    public boolean isRandomlyTicking(BlockState state)
    {
        return state.getValue(ENABLED);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        if (level.getBlockEntity(pos) instanceof HeaterBlockEntity heater){
            heater.checkHasRanOut();
        }
        super.randomTick(state, level, pos, randomSource);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {

        if (state.getValue(ENABLED)) {

            if (random.nextInt(10) == 0) {
                level.playLocalSound(
                        pos.getX() + 0.5D,
                        pos.getY() + 0.5D,
                        pos.getZ() + 0.5D,
                        SoundEvents.CAMPFIRE_CRACKLE,
                        SoundSource.BLOCKS,
                        0.5F + random.nextFloat(),
                        random.nextFloat() * 0.2F,
                        false
                );
            }

            if (random.nextInt(3) == 0 && level.isEmptyBlock(pos.above())) {
                level.addParticle(
                        net.minecraft.core.particles.ParticleTypes.SMOKE,
                        pos.getX() + 0.5D,
                        pos.getY() + 1.0D,
                        pos.getZ() + 0.5D,
                        0.0D, 0.0D, 0.0D
                );
            }
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof HeaterBlockEntity heater) {
            heater.checkHasRanOut();
            ItemStack stack = player.getItemInHand(hand);

            if (stack.isEmpty() && player.isShiftKeyDown()) {
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlockAndUpdate(pos, state.setValue(ENABLED, false));
                heater.checkHasRanOut();
                heater.resetCounter();
                return InteractionResult.SUCCESS;
            }

            if (FluidHelpers.transferBetweenBlockEntityAndItem(stack, heater, player, hand)) {
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                heater.markForSync();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level p_153212_, BlockState p_153213_, BlockEntityType<T> p_153214_) {
        return p_153212_.isClientSide ? null : (level, pos, state, entity) -> {
            if (entity instanceof HeaterBlockEntity heater) {
                HeaterBlockEntity.tick(level, pos, state, heater);
            }
        };
    }
}
