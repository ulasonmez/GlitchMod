package co.blumeplugins.glitchmod.item;

import co.blumeplugins.glitchmod.GlitchMod;
import co.blumeplugins.glitchmod.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GlitchMod.MOD_ID);

    // Example creative tab. Add new items/blocks inside the displayItems consumer.
    public static final RegistryObject<CreativeModeTab> BASEFORGEMOD_TAB = CREATIVE_MODE_TABS.register("baseforgemod_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> ModItems.ERROR.get().getDefaultInstance())
                    .title(Component.translatable("creativetab.baseforgemod_tab"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ERROR.get());
                        output.accept(ModBlocks.GLITCH_BLOCK.get().asItem());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
