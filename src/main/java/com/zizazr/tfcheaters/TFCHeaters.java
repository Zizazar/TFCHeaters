package com.zizazr.tfcheaters;

import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lumintorious.tfcambiental.api.AmbientalRegistry;
import com.mojang.logging.LogUtils;
import com.zizazr.tfcheaters.blockentities.HeaterBlockEntity;
import com.zizazr.tfcheaters.blocks.HeaterBlock;
import com.zizazr.tfcheaters.compat.HeaterTempProviders;
import com.zizazr.tfcheaters.compat.gtceu.GTIntegration;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(TFCHeaters.MODID)
public class TFCHeaters
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tfcheaters";

    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);



    // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
    public static final RegistryObject<Block> HEATER_BLOCK = BLOCKS.register("heater", HeaterBlock::new);
    // Creates a new BlockItem with the id "examplemod:example_block", combining the namespace and path
    public static final RegistryObject<Item> HEATER_BLOCK_ITEM = ITEMS.register("heater", () -> new BlockItem(HEATER_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<HeaterBlockEntity>> HEATER_BLOCK_ENTITY = BLOCK_ENTITIES.register("heater",
            () -> BlockEntityType.Builder.of(
                    HeaterBlockEntity::new,
                    HEATER_BLOCK.get()
            ).build(null)
    );

    // Common creative tab for TFC Heaters
    public static final RegistryObject<CreativeModeTab> HEATER_TAB = CREATIVE_MODE_TABS.register("tfc_heaters", () -> CreativeModeTab.builder()
            .icon(() -> HEATER_BLOCK_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(HEATER_BLOCK_ITEM.get());
            }).build());

    public TFCHeaters(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        BLOCK_ENTITIES.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);


        registerAmbientalIntegration();

        if (ModList.get().isLoaded("gtceu")) {
            LOGGER.info("GTCEU detected, initializing integration");
            GTIntegration.init(modEventBus);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == HEATER_TAB.getKey()) {
            event.accept(HEATER_BLOCK_ITEM.get());

            if (ModList.get().isLoaded("gtceu")) {
                GTIntegration.addItemsToCreativeTab(event);
            }
        }
    }

    public void registerAmbientalIntegration() {
        AmbientalRegistry.BLOCK_ENTITIES.register(HeaterTempProviders::handleHeater);
    }
}
