package com.hayata.ultraman.init;

import com.hayata.ultraman.UltramanMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UltramanMod.MODID);

    public static final RegistryObject<SoundEvent> TRANSFORM = register("transform");
    public static final RegistryObject<SoundEvent> LAND = register("land");
    public static final RegistryObject<SoundEvent> TIMER_BEEP = register("timer_beep");
    public static final RegistryObject<SoundEvent> BEAM = register("beam");
    public static final RegistryObject<SoundEvent> SLASH = register("slash");
    public static final RegistryObject<SoundEvent> CHOP = register("chop");
    public static final RegistryObject<SoundEvent> BARRIER = register("barrier");
    public static final RegistryObject<SoundEvent> TELEPORT = register("teleport");
    public static final RegistryObject<SoundEvent> PUNCH = register("punch");
    public static final RegistryObject<SoundEvent> GIANT_STEP = register("giant_step");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(UltramanMod.MODID, name)));
    }
}
