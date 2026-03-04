package com.zizazr.tfcheaters.compat.jade.components;

import com.zizazr.tfcheaters.Config;
import com.zizazr.tfcheaters.compat.jade.HeatersJadePlugin;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import static com.zizazr.tfcheaters.utils.ComponentFormat.getHeatColor;


public enum HeaterComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getServerData().contains("Remaining") && accessor.getServerData().contains("BurnTime")) {
            long remaining = accessor.getServerData().getLong("Remaining");
            long burnTime = accessor.getServerData().getLong("BurnTime");
            float heat = accessor.getServerData().getFloat("Heat");

            if (heat > 0.1f) {
                tooltip.add(Component.translatable("tooltip.tfcheaters.heat_temp")
                        .append(Component.literal(String.format("%.1f°C", heat)).withStyle(getHeatColor(heat, (float) Config.heaterMaxHeat))
                        ));
            }
            if (remaining > 0) {
                tooltip.add(Component.translatable("tfc.jade.burn_rate", burnTime));
                tooltip.add(Component.translatable("tfc.jade.time_left", Calendars.SERVER.getTimeDelta(remaining)));
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return HeatersJadePlugin.HEATER_DATA;
    }
}