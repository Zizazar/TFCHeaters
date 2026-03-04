package com.zizazr.tfcheaters;

import com.zizazr.tfcheaters.TFCHeaters;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.stream.Collectors;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Forge's config APIs
@Mod.EventBusSubscriber(modid = TFCHeaters.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue HEATER_CAPACITY = BUILDER
            .comment("Capacity of Heater")
            .defineInRange("heater", 250, 0, Integer.MAX_VALUE);

    private static final ForgeConfigSpec.DoubleValue HEATER_MAX_HEAT = BUILDER
            .comment("Maximum heat level of the heater")
            .defineInRange("heaterMaxHeat", 10, 0.0, Double.MAX_VALUE);
    private static final ForgeConfigSpec.DoubleValue HEATER_HEAT_RATE = BUILDER
            .comment("Heat increase per tick when fuel is burning")
            .defineInRange("heaterHeatRate", 0.01, 0.0, Double.MAX_VALUE);

    private static final List<String> DEFAULT_FUELS = List.of(
            "tfc:olive_oil,1600",
            "tfc:fish_oil,1600"
    );

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> HEATER_FUELS = BUILDER
            .comment("List of fuels for the heater. Format: 'modid:fluid_name,burn_time_in_ticks'")
            .defineList("heaterFuels", DEFAULT_FUELS, obj -> {
                if (!(obj instanceof String str)) return false;
                String[] parts = str.split(",");
                if (parts.length != 2) return false;
                try {
                    Integer.parseInt(parts[1].trim());
                    ResourceLocation rl = ResourceLocation.parse(parts[0].trim());
                    return ForgeRegistries.FLUIDS.containsKey(rl);
                } catch (NumberFormatException e) {
                    return false;
                }
            });


    static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int heaterCapacity;
    public static Map<Fluid,Integer> heaterFuels;
    public static double heaterMaxHeat;
    public static double heaterHeatRate;

    @SuppressWarnings("removal")
    public static void buildFuelCache() {
        heaterFuels = new HashMap<>();

        for (String entry : HEATER_FUELS.get()) {
            String[] parts = entry.split(",");
            if (parts.length == 2) {
                try {
                    ResourceLocation rl = new ResourceLocation(parts[0].trim());

                    Fluid fluid = ForgeRegistries.FLUIDS.getValue(rl);

                    int time = Integer.parseInt(parts[1].trim());


                    if (fluid != null) {
                        heaterFuels.put(fluid, time);
                    }
                } catch (Exception e) {
                    TFCHeaters.LOGGER.error("Invalid heater fuel: {}", entry, e);
                }
            }
        }
    }


    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        heaterCapacity = HEATER_CAPACITY.get();
        buildFuelCache();
        heaterMaxHeat = HEATER_MAX_HEAT.get();
        heaterHeatRate = HEATER_HEAT_RATE.get();
    }
}
