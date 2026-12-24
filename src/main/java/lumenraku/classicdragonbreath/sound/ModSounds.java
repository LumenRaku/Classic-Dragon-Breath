package lumenraku.classicdragonbreath.sound;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Sounds that use the original files of the 1.12.2 Ice and Fire RLCraft 2.2.9.
 * Ice and Fire 1.20 has mono versions of the breath sounds and uses the vanilla lightning impact for chain lightning.
 */
public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ClassicDragonBreath.MODID);

    public static final RegistryObject<SoundEvent> FIRE_BREATH = register("firedragon_breath");
    public static final RegistryObject<SoundEvent> ICE_BREATH = register("icedragon_breath");
    public static final RegistryObject<SoundEvent> LIGHTNING_BREATH = register("lightningdragon_breath");
    /** Plays at the first target hit by chain lightning (one of 5 at random). */
    public static final RegistryObject<SoundEvent> LIGHTNING_STRIKE = register("lightning_strike");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ClassicDragonBreath.MODID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
