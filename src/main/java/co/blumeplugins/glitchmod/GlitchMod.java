package co.blumeplugins.glitchmod;

import co.blumeplugins.glitchmod.block.ModBlocks;
import co.blumeplugins.glitchmod.block.entity.ModBlockEntities;
import co.blumeplugins.glitchmod.entity.ModEntities;
import co.blumeplugins.glitchmod.item.ModCreativeModTabs;
import co.blumeplugins.glitchmod.item.ModItems;
import co.blumeplugins.glitchmod.sound.ModSounds;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(GlitchMod.MOD_ID)
public class GlitchMod {
    public static final String MOD_ID = "glitchmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GlitchMod(FMLJavaModLoadingContext context) {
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
