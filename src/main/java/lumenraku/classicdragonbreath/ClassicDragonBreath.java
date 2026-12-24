package lumenraku.classicdragonbreath;

import com.mojang.logging.LogUtils;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.entity.ModEntities;
import lumenraku.classicdragonbreath.network.BreathNetwork;
import lumenraku.classicdragonbreath.particle.ModParticles;
import lumenraku.classicdragonbreath.sound.ModSounds;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Classic Dragon Breath.
 * Turns the attack breath of Ice and Fire dragons back into 1.12.2 RLCraft-style projectiles.
 */
@Mod(ClassicDragonBreath.MODID)
public class ClassicDragonBreath {
    public static final String MODID = "classicdragonbreath";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ClassicDragonBreath() {
        IafCompat.get(); // Stops here with a clear message if this Ice and Fire version is not supported.
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BreathConfig.SPEC);
        ModEntities.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModParticles.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModSounds.register(FMLJavaModLoadingContext.get().getModEventBus());
        BreathNetwork.register();
    }
}
