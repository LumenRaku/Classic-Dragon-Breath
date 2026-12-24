package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.entity.LightningBreathProjectile;
import lumenraku.classicdragonbreath.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** Entity damage of breath blasts. Runs in its own batch because the radius reaches mobs of neighboring tests. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class BlastGameTests {
    static final String BATCH = "cdb_blast";
    private static final String OFF_BATCH = "cdb_blast_off";
    private static final Vec3 BLAST_CENTER = new Vec3(8.5D, 2.0D, 8.5D);

    private static EntityDragonBase dragon(GameTestHelper h, EntityType<? extends EntityDragonBase> type) {
        return BreathGameTests.stageFourDragon(h, type, new BlockPos(1, 7, 1));
    }

    private static boolean frozen(Entity entity) {
        return EntityDataProvider.getCapability(entity).map(d -> d.frozenData.isFrozen).orElse(false);
    }

    @GameTest(template = "platform", batch = BATCH)
    public static void iceBlastHurtsAndFreezesNearby(GameTestHelper h) {
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.ICE_DRAGON.get());
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(BLAST_CENTER), 5F);
        h.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "Ice blast did not hurt the nearby zombie");
        h.assertTrue(frozen(zombie), "Zombie hit by the ice blast is not frozen");
        h.succeed();
    }

    @GameTest(template = "platform", batch = BATCH)
    public static void lightningBlastHurtsNearby(GameTestHelper h) {
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get());
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.LIGHTNING, h.absoluteVec(BLAST_CENTER), 5F);
        h.assertTrue(zombie.getHealth() < zombie.getMaxHealth(), "Lightning blast did not hurt the nearby zombie");
        h.succeed();
    }

    /** In 2.2.9 fire blasts do not hurt entities. */
    @GameTest(template = "platform", batch = BATCH)
    public static void fireBlastDoesNotHurt(GameTestHelper h) {
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.FIRE_DRAGON.get());
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(9, 2, 8));
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.FIRE, h.absoluteVec(BLAST_CENTER), 12.5F);
        h.assertTrue(zombie.getHealth() == zombie.getMaxHealth(), "Fire blast must not hurt entities, zombie health: " + zombie.getHealth());
        h.succeed();
    }

    /** Pets of the same owner take 1/6, others 1/3. Compares two wolves at the same distance. */
    @GameTest(template = "platform", batch = BATCH)
    public static void sameOwnerPetTakesLess(GameTestHelper h) {
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.ICE_DRAGON.get());
        UUID owner = UUID.randomUUID();
        dragon.setTame(true);
        dragon.setOwnerUUID(owner);
        Wolf pet = h.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(6, 2, 8));
        pet.setTame(true);
        pet.setOwnerUUID(owner);
        Wolf stray = h.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(10, 2, 8));
        float petBefore = pet.getHealth();
        float strayBefore = stray.getHealth();
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(BLAST_CENTER), 2F);
        float petLoss = petBefore - pet.getHealth();
        float strayLoss = strayBefore - stray.getHealth();
        h.assertTrue(petLoss > 0, "Pet of the same owner took no damage");
        h.assertTrue(petLoss < strayLoss * 0.75F, "Pet damage was not reduced: pet " + petLoss + ", stray " + strayLoss);
        h.succeed();
    }

    /** In 2.2.9 the lightning projectile has no direct hit damage, only its blast. */
    @GameTest(template = "platform", batch = BATCH)
    public static void lightningDirectHitOnlyBlasts(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.stageTwoDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(1, 5, 1));
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(12, 2, 12));
        SourceWatcher watcher = new SourceWatcher(zombie);
        MinecraftForge.EVENT_BUS.register(watcher);
        BreathGameTests.launch(h, ModEntities.LIGHTNING_BREATH.get(), dragon, new Vec3(8.5, 3, 12.5), new Vec3(12.5, 3, 12.5));
        h.succeedWhen(() -> {
            h.assertTrue(watcher.blast, "No blast damage where the lightning projectile hit");
            MinecraftForge.EVENT_BUS.unregister(watcher);
            h.assertTrue(!watcher.direct, "Lightning projectile dealt direct hit damage");
        });
    }

    /** Blasts use the 1.12.2 rules too: lightning turns sand into fulgurite. */
    @GameTest(template = "platform", batch = BATCH)
    public static void lightningBlastMakesFulgurite(GameTestHelper h) {
        BlockPos floor = new BlockPos(8, 1, 8);
        h.setBlock(floor, net.minecraft.world.level.block.Blocks.SAND);
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get());
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.LIGHTNING, h.absoluteVec(BLAST_CENTER), 5F);
        h.assertBlockPresent(IafTestSupport.lightningSand(), floor);
        h.succeed();
    }

    @BeforeBatch(batch = OFF_BATCH)
    public static void disableBlastDamage(ServerLevel level) {
        BreathConfig.BLAST_HURTS_ENTITIES.set(false);
    }

    @AfterBatch(batch = OFF_BATCH)
    public static void enableBlastDamage(ServerLevel level) {
        BreathConfig.BLAST_HURTS_ENTITIES.set(true);
    }

    @GameTest(template = "platform", batch = OFF_BATCH)
    public static void blastDamageCanBeTurnedOff(GameTestHelper h) {
        EntityDragonBase dragon = dragon(h, IafEntityRegistry.ICE_DRAGON.get());
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(BLAST_CENTER), 5F);
        h.assertTrue(zombie.getHealth() == zombie.getMaxHealth(), "Blast dealt damage with the option off");
        h.succeed();
    }

    /** Records whether a zombie was hurt by the blast (caused by the dragon) or by the projectile itself. */
    public static final class SourceWatcher {
        private final Entity target;
        volatile boolean blast;
        volatile boolean direct;

        SourceWatcher(Entity target) {
            this.target = target;
        }

        @SubscribeEvent
        public void onHurt(LivingAttackEvent event) {
            if (event.getEntity() != target) {
                return;
            }
            Entity direct = event.getSource().getDirectEntity();
            if (direct instanceof LightningBreathProjectile) {
                this.direct = true;
            } else if (direct instanceof EntityDragonBase) {
                this.blast = true;
            }
        }
    }
}
