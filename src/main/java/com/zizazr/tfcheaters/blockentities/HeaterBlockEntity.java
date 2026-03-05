package com.zizazr.tfcheaters.blockentities;

import com.zizazr.tfcheaters.TFHConfig;
import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.capabilities.FluidTankCallback;
import net.dries007.tfc.common.capabilities.InventoryFluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HeaterBlockEntity extends TickCounterBlockEntity implements FluidTankCallback {

    protected FluidTank tank;
    private final LazyOptional<IFluidHandler> tankOptional = LazyOptional.of(() -> tank);

    private float currentHeat = 0.0f;


    public HeaterBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(TFCHeaters.HEATER_BLOCK_ENTITY.get(), blockPos, blockState);
        tank = new InventoryFluidTank(TFHConfig.heaterCapacity, (stack) -> TFHConfig.heaterFuels.containsKey(stack.getFluid()), this);
    }


    public void checkHasRanOut() {
        if (level == null) return;
        
        BlockState state = getBlockState();

        if (!state.getValue(HeaterBlock.ENABLED)) return;

        Fluid fluid = tank.getFluid().getFluid();

        if (fluid == null) {
            resetCounter();
            level.setBlockAndUpdate(worldPosition, state.setValue(HeaterBlock.ENABLED, false));
        } else {
            int usage = Mth.floor((float) getTicksSinceUpdate() / getFuelBurnTime());

            if (usage >= 1) {
                resetCounter();
                markForSync();
                FluidStack used = tank.drain(usage, IFluidHandler.FluidAction.EXECUTE);
                if (this.tank.isEmpty() || used.getAmount() < usage) {
                    level.setBlockAndUpdate(worldPosition, state.setValue(HeaterBlock.ENABLED, false));
                }
            }
        }
    }

    public long getTimeRemaining() {
        if (getBlockState().getValue(HeaterBlock.ENABLED)) {
            return Math.max(0, (getFuelBurnTime() * tank.getFluidAmount()  - getTicksSinceUpdate()));
        }
        return 0;
    }

    public long getFuelBurnTime() {
        return tank.getFluidAmount() > 0 ? TFHConfig.heaterFuels.get(tank.getFluid().getFluid()) : 0;
    }

    public float getCurrentHeat() {
        return currentHeat;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HeaterBlockEntity entity) {
        boolean heatChanged = false;

        if (state.getValue(HeaterBlock.ENABLED)) {
            float targetHeat = (float) TFHConfig.heaterMaxHeat;
            if (entity.currentHeat < targetHeat) {
                entity.currentHeat = (float) Math.min(targetHeat, entity.currentHeat + TFHConfig.heaterHeatRate);
                heatChanged = true;
            }
        } else {
            if (entity.currentHeat > 0) {
                entity.currentHeat = (float) Math.max(0, entity.currentHeat - TFHConfig.heaterHeatRate);
                heatChanged = true;
            }
        }

        if (heatChanged) {
            entity.setChanged();
        }
    }
    @Override
    public void loadAdditional(CompoundTag tag) {
        super.loadAdditional(tag);
        tank.readFromNBT(tag.getCompound("Tank"));
        this.currentHeat = tag.getFloat("CurrentHeat");
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        tag.putFloat("CurrentHeat", this.currentHeat);
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return tankOptional.cast();
        }
        return super.getCapability(cap, side);
    }

    public boolean canFireStart() {
        return tank.getFluidAmount() > 0 && !getBlockState().getValue(HeaterBlock.ENABLED);
    }
}
