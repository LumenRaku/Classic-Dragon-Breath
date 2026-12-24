package lumenraku.classicdragonbreath.entity;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the three breath projectiles. They are not saved with the world. */
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ClassicDragonBreath.MODID);

    public static final RegistryObject<EntityType<FireBreathProjectile>> FIRE_BREATH = ENTITIES.register("fire_breath",
            () -> EntityType.Builder.<FireBreathProjectile>of(FireBreathProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().build("fire_breath"));

    public static final RegistryObject<EntityType<IceBreathProjectile>> ICE_BREATH = ENTITIES.register("ice_breath",
            () -> EntityType.Builder.<IceBreathProjectile>of(IceBreathProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().build("ice_breath"));

    public static final RegistryObject<EntityType<LightningBreathProjectile>> LIGHTNING_BREATH = ENTITIES.register("lightning_breath",
            () -> EntityType.Builder.<LightningBreathProjectile>of(LightningBreathProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().build("lightning_breath"));

    private ModEntities() {
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
    }
}
