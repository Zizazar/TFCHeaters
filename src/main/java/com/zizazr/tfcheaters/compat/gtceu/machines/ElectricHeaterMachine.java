package com.zizazr.tfcheaters.compat.gtceu.machines;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.TooltipsPanel;
import com.gregtechceu.gtceu.api.gui.widget.ToggleButtonWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.sound.AutoReleasedSound;
import com.gregtechceu.gtceu.api.sound.SoundEntry;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.network.GTNetwork;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.lowdragmc.lowdraglib.gui.widget.*;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.compat.gtceu.GTHeaterTargetTempChangePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.openjdk.nashorn.internal.objects.annotations.Getter;
import org.openjdk.nashorn.internal.objects.annotations.Setter;

import java.util.List;
import java.util.Map;

public class ElectricHeaterMachine extends TieredEnergyMachine implements IFancyUIMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ElectricHeaterMachine.class, TieredEnergyMachine.MANAGED_FIELD_HOLDER);

    private static final float HEAT_STEP = 0.5f;

    static int MAX_HEAT(int tier) {
        return Mth.floor(10 * Math.pow(1.5, tier));
    }
    public static int CONSUMPTION(int tier) {
        return (int) Math.pow(2, tier + 2);
    }

    public static int RANGE(int tier) {
        return 8 * tier;
    }

    public HeaterState state;

    @Persisted
    private boolean isWorkingEnabled = true;

    @Persisted
    private float heat = 0;

    @DescSynced
    @Persisted
    private float targetHeatPercent = 1;

    private AutoReleasedSound sound;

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

    @Override
    public void onUnload() {
        stopWorkingSound();
        super.onUnload();
    }

    private void playWorkingSound() {
        if (sound != null) return;
        sound = GTSoundEntries.FURNACE.playAutoReleasedSound(this::isWorkingEnabled, getPos(), true, 0, 0.2f, 0.5f);
    }
    private void stopWorkingSound() {
        if (sound == null) return;
        sound.release();
        sound = null;
    }
    private void changeState(HeaterState newState) {
        if (this.state == newState) return;
        var old = state;
        this.state = newState;
        onStateChange(newState, old);
    }

    private void onStateChange(HeaterState stateNew, HeaterState stateOld) {
        if (isWorkingEnabled)
            playWorkingSound();
        else
            stopWorkingSound();

    }

    private void tick() {
        float targetHeat = targetHeatPercent * MAX_HEAT(tier);
        if (energyContainer.getEnergyStored() >= CONSUMPTION(tier) && isWorkingEnabled) {
            energyContainer.removeEnergy(CONSUMPTION(tier));
            if (Math.abs(heat - targetHeat) < HEAT_STEP) {
                heat = targetHeat;
                changeState(HeaterState.WORKING);
            } else if (heat < targetHeat) {
                heat += HEAT_STEP;
                changeState(HeaterState.HEATING);
            } else if (heat > targetHeat) {
                heat -= HEAT_STEP;
                changeState(HeaterState.COOLING);
            }
        } else {
            if (heat > 0) {
                heat -= HEAT_STEP;
                changeState(HeaterState.COOLING);
            } else {
                changeState(HeaterState.IDLE);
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
    protected final boolean isWorkingEnabled() {return isWorkingEnabled;}
    protected final void setWorkingEnabled(boolean enabled) {isWorkingEnabled = enabled;}


    private void addDisplayText(List<Component> components) {
        components.add(getStateText(state));
        if (isWorkingEnabled) {
            components.add(Component.translatable("gtceu.top.energy_consumption").append(" ")
                    .append(Component.translatable("gtceu.recipe.eu.total",
                                    FormattingUtil.formatNumbers(CONSUMPTION(tier)))));
        }
        components.add(Component.translatable("gui.tfc_heaters.target_heat", String.format("%.1f", getTargetHeat())));
        components.add(Component.translatable("gui.tfc_heaters.current_heat", String.format("%.1f", heat)));
    }

    @Override
    public Widget createUIWidget() {
        var group = new WidgetGroup(0, 0, 172, 100);
        group.setBackground(GuiTextures.BACKGROUND);
        var screen = new DraggableScrollableWidgetGroup(5, 4, 162, 50).setBackground(GuiTextures.DISPLAY);
        screen.addWidget(new ComponentPanelWidget(4, 5, this::addDisplayText)
                .setMaxWidthLimit(156));
        group.addWidget(screen);
        var settings = new WidgetGroup(5, 60, 162, 30);
        var centerX = group.getSize().width / 2;

        var sliderLabel = new LabelWidget(centerX - 50, 0, Component.translatable("gui.tfc_heaters.heat_slider_label"));
        settings.addWidget(sliderLabel);

        var heatSlider = new SliderWidget(centerX - 50, 10, 100, 10);
        heatSlider.setBackground(GuiTextures.SLIDER_BACKGROUND);
        heatSlider.setHandleTexture(GuiTextures.BUTTON);
        heatSlider.setHandleHoverTexture(GuiTextures.VANILLA_BUTTON);
        heatSlider.setDirection(SliderWidget.SliderDirection.HORIZONTAL);
        heatSlider.setMinAmount(0);
        heatSlider.setMaxAmount(1);
        heatSlider.setSliderValueProvider(() -> targetHeatPercent);
        heatSlider.setSliderCallback(amount -> {
            setTargetHeatPercent(amount);
            GTNetwork.sendToServer(new GTHeaterTargetTempChangePacket(amount, this.getPos()));
        });
        settings.addWidget(heatSlider);

        var maxHeatLabel = new LabelWidget(heatSlider.getSelfPositionX() + heatSlider.getSizeWidth() + 2, heatSlider.getSelfPositionY(), String.valueOf(MAX_HEAT(tier)));
        settings.addWidget(maxHeatLabel);

        var minHeatLabel = new LabelWidget(heatSlider.getSelfPositionX() - 8, heatSlider.getSelfPositionY(), String.valueOf(0));
        settings.addWidget(minHeatLabel);

        var workingSwitch = new ToggleButtonWidget(2, 2, 18, 18,
                GuiTextures.BUTTON_POWER, this::isWorkingEnabled, this::setWorkingEnabled);
        settings.addWidget(workingSwitch);

        group.addWidget(settings);
        return group;
    }

    public enum HeaterState {
        IDLE,
        HEATING,
        COOLING,
        WORKING
    }

    public static Component getStateText(HeaterState state) {
        if (state == null) state = HeaterState.IDLE;
        return switch (state) {
            case IDLE -> Component.translatable("tooltip.tfcheaters.idle").withStyle(ChatFormatting.GRAY);
            case COOLING -> Component.translatable("tooltip.tfcheaters.cooling").withStyle(ChatFormatting.AQUA);
            case HEATING -> Component.translatable("tooltip.tfcheaters.heating").withStyle(ChatFormatting.RED);
            case WORKING -> Component.translatable("tooltip.tfcheaters.working").withStyle(ChatFormatting.YELLOW);
        };
    }
}
