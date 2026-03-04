package com.zizazr.tfcheaters.utils;

import net.minecraft.ChatFormatting;

public class ComponentFormat {
    public static ChatFormatting getHeatColor(float heat, float maxHeat) {
        if (heat > maxHeat * 0.9f) {
            return ChatFormatting.RED;
        } else if (heat > maxHeat * 0.5f) {
            return ChatFormatting.GOLD;
        } else {
            return ChatFormatting.YELLOW;
        }
    }
}
