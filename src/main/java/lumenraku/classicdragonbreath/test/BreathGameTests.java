package lumenraku.classicdragonbreath.test;

import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.entity.FireBreathProjectile;
import lumenraku.classicdragonbreath.entity.IceBreathProjectile;
import lumenraku.classicdragonbreath.entity.LightningBreathProjectile;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.Entity;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.BreathShooter;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import lumenraku.classicdragonbreath.entity.DragonBreathProjectile;
import lumenraku.classicdragonbreath.entity.ModEntities;
import com.github.alexthe666.iceandfire.entity.EntityDreadQueen;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * In-game tests, run with `gradlew runGameTestServer`.
 * The platform structure is 16x8x16 with one layer of stone at relative y=1.
 */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class BreathGameTests {
    // GameTest places structures one block up, so the stone floor is at y=1 and the air starts at y=2.
    private static final BlockPos FLOOR_CENTER = new BlockPos(8, 1, 8);
    private static final Vec3 BLAST_CENTER = new Vec3(8.5D, 2.0D, 8.5D);

    /** Spawns a stage 4 dragon (75 days old) without AI above the test area. */
    static <T extends EntityDragonBase> T stageFourDragon(GameTestHelper h, EntityType<T> type, BlockPos at) {
        T dragon = h.spawnWithNoFreeWill(type, at);
        dragon.growDragon(75);
        return dragon;
    }

    static EntityDragonBase idleFireDragon(GameTestHelper h) {
        return stageFourDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 7, 1));
    }

    // Elemental blasts

    @GameTest(template = "platform")
    public static void fireExplosionCharsStone(GameTestHelper h) {
        EntityDragonBase dragon = idleFireDragon(h);
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.FIRE, h.absoluteVec(BLAST_CENTER), 10F);
        h.assertBlockPresent(IafBlockRegistry.CHARRED_STONE.get(), FLOOR_CENTER);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void noGriefingLeavesBlocks(GameTestHelper h) {
        GameRules.BooleanValue griefing = h.getLevel().getGameRules().getRule(GameRules.RULE_MOBGRIEFING);
        boolean before = griefing.get();
        griefing.set(false, h.getLevel().getServer());
        try {
            EntityDragonBase dragon = idleFireDragon(h);
            ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.FIRE, h.absoluteVec(BLAST_CENTER), 10F);
            h.assertBlockPresent(net.minecraft.world.level.block.Blocks.STONE, FLOOR_CENTER);
        } finally {
            griefing.set(before, h.getLevel().getServer());
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void dragonProofBlockUntouched(GameTestHelper h) {
        h.setBlock(FLOOR_CENTER, IafBlockRegistry.DRAGON_BONE_BLOCK.get());
        EntityDragonBase dragon = idleFireDragon(h);
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.FIRE, h.absoluteVec(BLAST_CENTER), 10F);
        h.assertBlockPresent(IafBlockRegistry.DRAGON_BONE_BLOCK.get(), FLOOR_CENTER);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void iceExplosionFreezesStone(GameTestHelper h) {
        EntityDragonBase dragon = stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 7, 1));
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(BLAST_CENTER), 10F);
        h.assertBlockPresent(IafBlockRegistry.FROZEN_STONE.get(), FLOOR_CENTER);
        h.succeed();
    }

    /** Repeated ice blasts in one spot must not turn snow layers into frozen dirt and pile up. */
    @GameTest(template = "platform")
    public static void repeatedIceDoesNotStackUp(GameTestHelper h) {
        EntityDragonBase dragon = stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 7, 1));
        for (int i = 0; i < 8; i++) {
            ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(BLAST_CENTER), 10F);
        }
        for (BlockPos rel : BlockPos.betweenClosed(new BlockPos(2, 2, 2), new BlockPos(14, 6, 14))) {
            h.assertBlockNotPresent(IafBlockRegistry.FROZEN_DIRT.get(), rel);
        }
        h.succeed();
    }

    // Breath projectiles

    static EntityDragonBase stageTwoDragon(GameTestHelper h, EntityType<? extends EntityDragonBase> type, BlockPos at) {
        EntityDragonBase dragon = h.spawnWithNoFreeWill(type, at);
        dragon.growDragon(25);
        return dragon;
    }

    /** Fires a projectile between two relative positions with the acceleration of a dragon on the ground. */
    static DragonBreathProjectile launch(GameTestHelper h, EntityType<? extends DragonBreathProjectile> type,
                                         EntityDragonBase dragon, Vec3 fromRel, Vec3 toRel) {
        Level level = h.getLevel();
        DragonBreathProjectile p = type.create(level);
        Vec3 from = h.absoluteVec(fromRel);
        Vec3 dir = h.absoluteVec(toRel).subtract(from);
        p.setup(dragon, from, lumenraku.classicdragonbreath.breath.BreathMath.acceleration(dir.x, dir.y, dir.z, false, 1));
        level.addFreshEntity(p);
        return p;
    }

    @GameTest(template = "platform")
    public static void fireProjectileHitsZombie(GameTestHelper h) {
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 5, 1));
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(12, 2, 12));
        float max = zombie.getMaxHealth();
        launch(h, ModEntities.FIRE_BREATH.get(), dragon, new Vec3(8.5, 3, 12.5), new Vec3(12.5, 3, 12.5));
        h.succeedWhen(() -> {
            h.assertTrue(zombie.getHealth() <= max - 3.0F, "Direct hit did not deal 3 damage: " + zombie.getHealth());
            h.assertTrue(zombie.isOnFire(), "Target is not on fire");
        });
    }

    @GameTest(template = "platform")
    public static void projectileIgnoresShooterAndParts(GameTestHelper h) {
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(8, 2, 8));
        // Health is not enough here, because parts ignore damage from their own dragon. Checks for the collision itself.
        SelfHitWatcher watcher = new SelfHitWatcher(dragon);
        MinecraftForge.EVENT_BUS.register(watcher);
        Vec3 head = h.relativeVec(dragon.getHeadPosition());
        launch(h, ModEntities.FIRE_BREATH.get(), dragon, head, new Vec3(8.5, 3, 8.5));
        h.runAfterDelay(40, () -> {
            MinecraftForge.EVENT_BUS.unregister(watcher);
            h.assertTrue(watcher.hit == null, "Projectile hit its own dragon or a part of it: " + watcher.hit);
            h.succeed();
        });
    }

    @GameTest(template = "platform", timeoutTicks = 200)
    public static void projectileSkipsControllingPassenger(GameTestHelper h) {
        if (IafTestSupport.official()) { // There is no Dread Queen or Black Frost Dragon.
            h.succeed();
            return;
        }
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.BLACK_FROST_DRAGON.get(), new BlockPos(8, 2, 8));
        EntityDreadQueen queen = h.spawnWithNoFreeWill(IafEntityRegistry.DREAD_QUEEN.get(), new BlockPos(8, 4, 8));
        queen.startRiding(dragon, true);
        // Dragons of neighboring tests may attack the queen, so only look for hits from this dragon.
        ProjectileHitWatcher watcher = new ProjectileHitWatcher(queen, dragon);
        MinecraftForge.EVENT_BUS.register(watcher);
        Vec3 queenRel = h.relativeVec(queen.position().add(0, 1, 0));
        DragonBreathProjectile p = launch(h, ModEntities.ICE_BREATH.get(), dragon, queenRel.add(-4, 0, 0), queenRel);
        h.runAfterDelay(60, () -> {
            MinecraftForge.EVENT_BUS.unregister(watcher);
            h.assertTrue(!watcher.hit, "Riding Dread Queen was hit by the projectile");
            // The projectile passes through the rider, so make sure it got past the queen.
            h.assertTrue(p.isRemoved() || p.getX() > queen.getX() + 1, "Projectile did not reach the queen");
            h.succeed();
        });
    }

    @GameTest(template = "platform", timeoutTicks = 220)
    public static void projectileExpiresAfterLifetime(GameTestHelper h) {
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 5, 1));
        DragonBreathProjectile p = launch(h, ModEntities.FIRE_BREATH.get(), dragon, new Vec3(8.5, 4, 8.5), new Vec3(8.5, 100, 8.5));
        h.runAfterDelay(150, () -> h.assertTrue(!p.isRemoved(), "Removed before its lifetime ended"));
        h.runAfterDelay(165, () -> {
            h.assertTrue(p.isRemoved(), "Still there after its lifetime of 160 ticks");
            h.succeed();
        });
    }

    @GameTest(template = "platform")
    public static void iceProjectileFreezes(GameTestHelper h) {
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 5, 1));
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(12, 2, 12));
        launch(h, ModEntities.ICE_BREATH.get(), dragon, new Vec3(8.5, 3, 12.5), new Vec3(12.5, 3, 12.5));
        h.succeedWhen(() -> h.assertTrue(
                EntityDataProvider.getCapability(zombie).map(d -> d.frozenData.isFrozen).orElse(false),
                "Not frozen after an ice projectile hit"));
    }

    @GameTest(template = "platform")
    public static void shooterRespectsInterval(GameTestHelper h) {
        EntityDragonBase dragon = stageTwoDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 5, 1));
        Vec3 target = h.absoluteVec(new Vec3(12.5, 3, 12.5));
        dragon.tickCount = 9;
        h.assertTrue(BreathShooter.fireAt(dragon, target) != null, "Did not fire at tickCount 9 (a multiple of 3)");
        dragon.tickCount = 10;
        h.assertTrue(BreathShooter.fireAt(dragon, target) == null, "Fired at tickCount 10");
        dragon.tickCount = 11;
        h.assertTrue(BreathShooter.fireAt(dragon, target) == null, "Fired at tickCount 11");
        h.succeed();
    }

    // Mixins on real dragon breath

    private static final String DISABLED_BATCH = "cdb_breath_disabled";

    /** NoAI dragons still breathe at their target from aiStep. forceBreath makes them choose breath every tick. */
    private static EntityDragonBase breathingDragon(GameTestHelper h, EntityType<? extends EntityDragonBase> type, BlockPos at, BlockPos targetAt) {
        EntityDragonBase dragon = stageFourDragon(h, type, at);
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, targetAt);
        zombie.setInvulnerable(true);
        dragon.setTarget(zombie);
        dragon.setInvulnerable(true); // A dragon killed by a neighboring test could not breathe.
        return dragon;
    }

    private static int countOwned(GameTestHelper h, EntityDragonBase dragon, Class<? extends DragonBreathProjectile> kind) {
        return h.getLevel().getEntitiesOfClass(kind, dragon.getBoundingBox().inflate(64.0D), p -> p.getOwner() == dragon).size();
    }

    private static boolean ownsProjectile(GameTestHelper h, EntityDragonBase dragon, Class<? extends DragonBreathProjectile> kind) {
        return !h.getLevel().getEntitiesOfClass(kind, dragon.getBoundingBox().inflate(64.0D), p -> p.getOwner() == dragon).isEmpty();
    }

    /** Succeeds once every dragon has fired its kind of projectile. */
    private static void expectProjectiles(GameTestHelper h, Class<? extends DragonBreathProjectile> kind, EntityDragonBase... dragons) {
        boolean[] seen = new boolean[dragons.length];
        h.onEachTick(() -> {
            for (int i = 0; i < dragons.length; i++) {
                IafTestSupport.forceBreath(dragons[i]);
                seen[i] |= ownsProjectile(h, dragons[i], kind);
            }
        });
        h.succeedWhen(() -> {
            for (int i = 0; i < dragons.length; i++) {
                h.assertTrue(seen[i], dragons[i].getType().getDescriptionId() + " did not fire " + kind.getSimpleName() + " (" + state(dragons[i]) + ")");
            }
        });
    }

    @GameTest(template = "platform", timeoutTicks = 400)
    public static void fireDragonShootsProjectiles(GameTestHelper h) {
        EntityDragonBase dragon = breathingDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(3, 2, 3), new BlockPos(13, 2, 13));
        expectProjectiles(h, FireBreathProjectile.class, dragon);
    }

    @GameTest(template = "platform", timeoutTicks = 400)
    public static void iceAndBlackfrostShootProjectiles(GameTestHelper h) {
        EntityDragonBase ice = breathingDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(3, 2, 3), new BlockPos(13, 2, 3));
        if (IafTestSupport.official()) { // There is no Black Frost Dragon.
            expectProjectiles(h, IceBreathProjectile.class, ice);
            return;
        }
        EntityDragonBase blackfrost = breathingDragon(h, IafEntityRegistry.BLACK_FROST_DRAGON.get(), new BlockPos(3, 2, 13), new BlockPos(13, 2, 13));
        expectProjectiles(h, IceBreathProjectile.class, ice, blackfrost);
    }

    @GameTest(template = "platform", timeoutTicks = 400)
    public static void lightningDragonShootsProjectiles(GameTestHelper h) {
        EntityDragonBase dragon = breathingDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(3, 2, 3), new BlockPos(13, 2, 13));
        expectProjectiles(h, LightningBreathProjectile.class, dragon);
    }

    /** Dragon state for failure messages. */
    private static String state(EntityDragonBase dragon) {
        return "health " + dragon.getHealth() + ", dead " + dragon.isModelDead() + ", sleeping " + dragon.isSleeping()
                + ", breathing " + dragon.isBreathingFire() + ", target " + dragon.getTarget() + ", hurt by " + dragon.getLastHurtByMob()
                + ", tick " + dragon.tickCount + ", position " + dragon.position();
    }

    /** Ridden breath (riderShootFire). Without a target, projectiles can only come from this path. */
    @GameTest(template = "platform", timeoutTicks = 400)
    public static void riderBreathShootsProjectiles(GameTestHelper h) {
        EntityDragonBase fire = stageFourDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(3, 2, 3));
        EntityDragonBase ice = stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(3, 2, 13));
        EntityDragonBase lightning = stageFourDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(13, 2, 3));
        EntityDragonBase[] dragons = {fire, ice, lightning};
        for (EntityDragonBase dragon : dragons) {
            dragon.setInvulnerable(true); // A dragon killed by another one could not breathe.
        }
        Class<?>[] kinds = {FireBreathProjectile.class, IceBreathProjectile.class, LightningBreathProjectile.class};
        net.minecraft.world.entity.player.Player rider = h.makeMockPlayer();
        boolean[] seen = new boolean[3];
        h.onEachTick(() -> {
            for (int i = 0; i < 3; i++) {
                Vec3 head = dragons[i].getHeadPosition();
                rider.moveTo(head.x, head.y, head.z, dragons[i].getYRot(), 30.0F);
                @SuppressWarnings("unchecked")
                Class<? extends DragonBreathProjectile> kind = (Class<? extends DragonBreathProjectile>) kinds[i];
                // Only counts projectiles created by this riderShootFire call, not by the dragon's own attacks.
                int before = countOwned(h, dragons[i], kind);
                dragons[i].riderShootFire(rider);
                seen[i] |= countOwned(h, dragons[i], kind) > before;
            }
        });
        h.succeedWhen(() -> {
            for (int i = 0; i < 3; i++) {
                h.assertTrue(seen[i], dragons[i].getType().getDescriptionId() + " ridden breath fired no projectile (" + state(dragons[i]) + ")");
            }
        });
    }

    /**
     * Sweeping breath in flight (tryScorchTarget), used by air attacks in the official mod.
     * The original beam fires a DragonFireEvent, so only events and projectiles from this call are counted.
     */
    @GameTest(template = "platform", timeoutTicks = 400)
    public static void flyingScorchShootsProjectiles(GameTestHelper h) {
        EntityDragonBase[] dragons = {
                breathingDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(3, 2, 3), new BlockPos(13, 2, 13)),
                breathingDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(3, 2, 13), new BlockPos(13, 2, 13)),
                breathingDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(13, 2, 3), new BlockPos(13, 2, 13))};
        List<Class<? extends DragonBreathProjectile>> kinds =
                List.of(FireBreathProjectile.class, IceBreathProjectile.class, LightningBreathProjectile.class);
        boolean[] seen = new boolean[3];
        String[] beamed = {null};
        h.onEachTick(() -> {
            for (int i = 0; i < 3; i++) {
                int before = countOwned(h, dragons[i], kinds.get(i));
                BeamWatcher watcher = new BeamWatcher(dragons[i]);
                MinecraftForge.EVENT_BUS.register(watcher);
                try {
                    dragons[i].tryScorchTarget();
                } finally {
                    MinecraftForge.EVENT_BUS.unregister(watcher);
                }
                if (watcher.beamed) {
                    beamed[0] = dragons[i].getType().getDescriptionId();
                }
                seen[i] |= countOwned(h, dragons[i], kinds.get(i)) > before;
            }
        });
        h.succeedWhen(() -> {
            h.assertTrue(beamed[0] == null, beamed[0] + " used the original beam in flight");
            for (int i = 0; i < 3; i++) {
                h.assertTrue(seen[i], dragons[i].getType().getDescriptionId() + " fired no projectile in flight (" + state(dragons[i]) + ")");
            }
        });
    }

    /** Records whether the dragon used the original beam (stimulateFire). */
    public static final class BeamWatcher {
        private final EntityDragonBase dragon;
        boolean beamed;

        BeamWatcher(EntityDragonBase dragon) {
            this.dragon = dragon;
        }

        @SubscribeEvent
        public void onFire(com.github.alexthe666.iceandfire.api.event.DragonFireEvent event) {
            beamed |= event.getEntity() == dragon;
        }
    }

    /** The ice trail is smoke in the classic style and snowflakes in the modern one. The fire trail is always smoke. */
    @GameTest(template = "platform", batch = "cdb_render_style")
    public static void trailFollowsRenderStyle(GameTestHelper h) {
        IceBreathProjectile ice = ModEntities.ICE_BREATH.get().create(h.getLevel());
        FireBreathProjectile fire = ModEntities.FIRE_BREATH.get().create(h.getLevel());
        BreathConfig.BreathRenderStyle before = BreathConfig.RENDER_STYLE.get();
        try {
            BreathConfig.RENDER_STYLE.set(BreathConfig.BreathRenderStyle.CLASSIC);
            h.assertTrue(ice.getTrailParticle() == net.minecraft.core.particles.ParticleTypes.SMOKE, "Classic ice trail is not smoke");
            h.assertTrue(fire.getTrailParticle() == net.minecraft.core.particles.ParticleTypes.SMOKE, "Classic fire trail is not smoke");
            BreathConfig.RENDER_STYLE.set(BreathConfig.BreathRenderStyle.MODERN);
            h.assertTrue(ice.getTrailParticle() == net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, "Modern ice trail is not snowflakes");
            h.assertTrue(fire.getTrailParticle() == net.minecraft.core.particles.ParticleTypes.SMOKE, "Modern fire trail is not smoke");
        } finally {
            BreathConfig.RENDER_STYLE.set(before);
        }
        h.succeed();
    }

    @BeforeBatch(batch = DISABLED_BATCH)
    public static void disableBreath(ServerLevel level) {
        BreathConfig.ENABLED.set(false);
    }

    @AfterBatch(batch = DISABLED_BATCH)
    public static void enableBreath(ServerLevel level) {
        BreathConfig.ENABLED.set(true);
    }

    /** With the option off, dragons use the original beam and fire no projectiles. Runs in its own batch since the config is global. */
    @GameTest(template = "platform", timeoutTicks = 400, batch = DISABLED_BATCH)
    public static void disabledKeepsBeam(GameTestHelper h) {
        EntityDragonBase dragon = breathingDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(3, 2, 3), new BlockPos(13, 2, 13));
        boolean[] beamed = {false};
        h.onEachTick(() -> {
            IafTestSupport.forceBreath(dragon);
            beamed[0] |= dragon.isActuallyBreathingFire();
            h.assertTrue(!ownsProjectile(h, dragon, DragonBreathProjectile.class), "Projectile fired with the breath option off");
        });
        h.runAtTickTime(399, () -> {
            h.assertTrue(beamed[0], "Dragon never used the beam breath");
            h.succeed();
        });
    }

    /** Records whether an entity was hurt by a breath projectile of the given dragon. */
    public static final class ProjectileHitWatcher {
        private final Entity target;
        private final Entity shooter;
        volatile boolean hit;

        ProjectileHitWatcher(Entity target, Entity shooter) {
            this.target = target;
            this.shooter = shooter;
        }

        @SubscribeEvent
        public void onHurt(LivingAttackEvent event) {
            if (event.getEntity() == target && event.getSource().getDirectEntity() instanceof DragonBreathProjectile p
                    && p.getOwner() == shooter) {
                hit = true;
            }
        }
    }

    /** Records whether a breath projectile hit its own dragon or one of its parts. */
    public static final class SelfHitWatcher {
        private final EntityDragonBase dragon;
        volatile Entity hit;

        SelfHitWatcher(EntityDragonBase dragon) {
            this.dragon = dragon;
        }

        @SubscribeEvent
        public void onImpact(net.minecraftforge.event.entity.ProjectileImpactEvent event) {
            if (event.getProjectile() instanceof DragonBreathProjectile p && p.getOwner() == dragon
                    && event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult ehr) {
                Entity e = ehr.getEntity();
                if (e == dragon || e instanceof com.github.alexthe666.iceandfire.entity.EntityDragonPart part
                        && dragon.getUUID().equals(part.getParentId())) {
                    hit = e;
                }
            }
        }
    }
}
