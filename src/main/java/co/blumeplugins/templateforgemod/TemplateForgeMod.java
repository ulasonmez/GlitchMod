package co.blumeplugins.templateforgemod;

import co.blumeplugins.templateforgemod.block.ModBlocks;
import co.blumeplugins.templateforgemod.block.entity.ModBlockEntities;
import co.blumeplugins.templateforgemod.entity.ModEntities;
import co.blumeplugins.templateforgemod.item.ModCreativeModTabs;
import co.blumeplugins.templateforgemod.item.ModItems;
import co.blumeplugins.templateforgemod.sound.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(TemplateForgeMod.MOD_ID)
public class TemplateForgeMod {
    public static final String MOD_ID = "TemplateForgeMod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TemplateForgeMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // Register all DeferredRegisters to the mod event bus
        ModCreativeModTabs.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModEntities.register(modEventBus);
        ModSounds.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
    }
}
