package co.blumeplugins.glitchmod.item;

import co.blumeplugins.glitchmod.GlitchMod;
import co.blumeplugins.glitchmod.item.custom.ErrorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
        public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,
                        GlitchMod.MOD_ID);

        // Example item registration. Add more items below following the same pattern.
        public static final RegistryObject<Item> ERROR = ITEMS.register("error",
                        () -> new ErrorItem(new Item.Properties().stacksTo(64)));

        public static void register(IEventBus eventBus) {
                ITEMS.register(eventBus);
        }
}
