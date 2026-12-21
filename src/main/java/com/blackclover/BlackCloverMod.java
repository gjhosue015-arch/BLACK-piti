package com.blackclover;

import com.blackclover.config.BlackCloverConfig;
import com.blackclover.network.ModNetwork;
import com.blackclover.registry.ModBlockEntities;
import com.blackclover.registry.ModBlocks;
import com.blackclover.registry.ModCreativeTabs;
import com.blackclover.registry.ModItems;
import com.blackclover.registry.ModStructures;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BlackCloverMod.MODID)
public class BlackCloverMod {
    public static final String MODID = "blackclover";

    public BlackCloverMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModStructures.STRUCTURE_TYPES.register(bus);
        ModStructures.STRUCTURE_PIECES.register(bus);
        ModCreativeTabs.TABS.register(bus);
        bus.addListener(this::commonSetup);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BlackCloverConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BlackCloverConfig.CLIENT_SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
