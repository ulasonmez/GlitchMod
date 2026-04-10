package co.blumeplugins.glitchmod.sound;

import co.blumeplugins.glitchmod.GlitchMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GlitchMod.MOD_ID);

    // Example sound registration:
    // public static final RegistryObject<SoundEvent> MY_SOUND = registerSoundEvent("my_sound");

    // private static RegistryObject<SoundEvent> registerSoundEvent(String name) {
    //     return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
    //             new ResourceLocation(GlitchMod.MOD_ID, name)));
    // }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
