package com.zizazr.tfcheaters.compat.gtceu.machines;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.lowdragmc.lowdraglib.gui.widget.*;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.zizazr.tfcheaters.compat.gtceu.GTHeaterTargetTempChangePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class ElectricHeaterMachine extends TieredEnergyMachine implements IFancyUIMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ElectricHeaterMachine.class, TieredEnergyMachine.MANAGED_FIELD_HOLDER);

    private static final float HEAT_STEP = 0.5f;

    static int MAX_HEAT(int tier) {
        return Mth.floor(10 * Math.pow(1.5, tier));
    }

    public HeaterState state;

    @Persisted
    private float heat = 0;

    @DescSynced
    @Persisted
    private float targetHeatPercent = 0;

    public ElectricHeaterMachine(IMachineBlockEntity holder, int tier, Object... args) {
        super(holder, tier, args);
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (!isRemote()) {
            subscribeServerTick(this::tick);
        }
    }

    private void tick() {
        long energyCost = 30;
        float targetHeat = targetHeatPercent * MAX_HEAT(tier);

        if (energyContainer.getEnergyStored() >= energyCost) {
            energyContainer.removeEnergy(energyCost);
            if (Math.abs(heat - targetHeat) < HEAT_STEP) {
                heat = targetHeat;
                state = HeaterState.IDLE;
            } else if (heat < targetHeat) {
                heat += HEAT_STEP;
                state = HeaterState.HEATING;
            } else if (heat > targetHeat) {
                heat -= HEAT_STEP;
                state = HeaterState.COOLING;
            }
        } else {
            if (heat > 0) {
                heat -= HEAT_STEP;
                state = HeaterState.COOLING;
            } else {
                state = HeaterState.IDLE;
            }
        }
        heat = Mth.clamp(heat, 0, MAX_HEAT(tier));
    }

    public final void setTargetHeatPercent(float percent) {
        targetHeatPercent = Mth.clamp(percent, 0, 1);
    }
    public final float getTargetHeat() {
        return targetHeatPercent * MAX_HEAT(tier);
    }
    public final float getCurrentHeat() {
        return heat;
    }

    @Override
    public Widget createUIWidget() {
        var group = new WidgetGroup(0, 0, 172, 100);
        group.setBackground(GuiTextures.BACKGROUND);
        var centerX = group.getSize().width / 2;

        var heatBar = new ProgressWidget(ProgressWidget.JEIProgress, centerX - 50, 20, 100, 18,
                new ProgressTexture(IGuiTexture.EMPTY, GuiTextures.ENERGY_BAR_BASE));
        heatBar.setFillDirection(ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        heatBar.setBackground(GuiTextures.ENERGY_BAR_BACKGROUND);
        heatBar.setProgressSupplier(() -> heat / MAX_HEAT(tier));
        group.addWidget(heatBar);

        var heatLabel = new LabelWidget(0, 10, Component.translatable("gui.tfc_heaters.current_heat", String.format("%.1f", heat)));
        group.addWidget(heatLabel);

        var targetHeatLabel = new LabelWidget(1, 25, Component.translatable("gui.tfc_heaters.target_heat", String.format("%.1f", getTargetHeat())));
        group.addWidget(targetHeatLabel);

        var maxHeatLabel = new LabelWidget(2, 40, Component.literal(String.valueOf(MAX_HEAT(tier))));
        group.addWidget(maxHeatLabel);

        var heatSlider = new SliderWidget(centerX - 50, 50, 100, 10);
        heatSlider.setBackground(GuiTextures.SLIDER_BACKGROUND);
        heatSlider.setHandleTexture(GuiTextures.BUTTON);
        heatSlider.setHandleHoverTexture(GuiTextures.VANILLA_BUTTON);
        heatSlider.setDirection(SliderWidget.SliderDirection.HORIZONTAL);
        heatSlider.setMinAmount(0);
        heatSlider.setMaxAmount(1);
        heatSlider.setSliderValueProvider(() -> targetHeatPercent);
        heatSlider.setSliderCallback(amount -> {
            setTargetHeatPercent(amount);
            targetHeatLabel.setComponent(Component.translatable("gui.tfc_heaters.target_heat", String.format("%.1f", getTargetHeat())));
            GTNetwork.sendToServer(new GTHeaterTargetTempChangePacket(amount, this.getPos()));
        });
        group.addWidget(heatSlider);
        return group;
    }

    public enum HeaterState {
        IDLE,
        HEATING,
        COOLING
    }

    public static Component getStateText(HeaterState state) {
        return switch (state) {
            case IDLE -> Component.translatable("tooltip.tfcheaters.idle").withStyle(ChatFormatting.GRAY);
            case COOLING -> Component.translatable("tooltip.tfcheaters.cooling").withStyle(ChatFormatting.BLUE);
            case HEATING -> Component.translatable("tooltip.tfcheaters.heating").withStyle(ChatFormatting.RED);
        };
    }
}
