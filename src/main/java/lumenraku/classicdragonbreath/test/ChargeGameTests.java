package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonFireCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonIceCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonLightningCharge;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Checks that fire, ice and lightning charges fly and explode as in 1.12.2. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class ChargeGameTests {
    private static final String DISABLED_BATCH = "cdb_charge_disabled";

    /** A charge dropped onto the center of the floor from about dragon head height (y=5). */
    private static void dropCharge(GameTestHelper h, EntityDragonCharge charge) {
        Vec3 at = h.absoluteVec(new Vec3(8.5D, 5.0D, 8.5D));
        charge.setPos(at.x, at.y, at.z);
        h.getLevel().addFreshEntity(charge);
    }

    private static boolean anyBlock(GameTestHelper h, Block block) {
        for (int x = 0; x < 16; x++) {
            for (int y = 1; y < 8; y++) {
                for (int z = 0; z < 16; z++) {
                    if (h.getBlockState(new BlockPos(x, y, z)).is(block)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @GameTest(template = "platform")
    public static void chargeFliesAtClassicSpeed(GameTestHelper h) {
        EntityDragonBase fire = BreathGameTests.idleFireDragon(h);
        EntityDragonCharge fireCharge = new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), fire, 3, 0, 4);
        h.assertTrue(Math.abs(fireCharge.xPower - 0.042D) < 1e-6 && Math.abs(fireCharge.zPower - 0.056D) < 1e-6,
                "Fire charge acceleration is not 0.07: " + fireCharge.xPower + ", " + fireCharge.zPower);

        EntityDragonBase lightning = BreathGameTests.stageFourDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(12, 7, 12));
        lightning.setFlying(true);
        EntityDragonCharge bolt = new EntityDragonLightningCharge(IafEntityRegistry.LIGHTNING_DRAGON_CHARGE.get(), h.getLevel(), lightning, 0, -1, 0);
        h.assertTrue(Math.abs(bolt.yPower + 0.07D) < 1e-6, "Flying lightning charge acceleration is not 0.07: " + bolt.yPower);
        h.succeed();
    }

    @GameTest(template = "platform", timeoutTicks = 200)
    public static void fireChargeBreaksFloorAndLightsFire(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.idleFireDragon(h);
        dropCharge(h, new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), dragon, 0, -1, 0));
        h.succeedWhen(() -> {
            h.assertBlockNotPresent(Blocks.STONE, new BlockPos(8, 1, 8));
            h.assertTrue(anyBlock(h, Blocks.FIRE), "Fire charge left no fire");
        });
    }

    @GameTest(template = "platform", timeoutTicks = 200)
    public static void iceChargeLeavesIceSpikes(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 7, 1));
        dropCharge(h, new EntityDragonIceCharge(IafEntityRegistry.ICE_DRAGON_CHARGE.get(), h.getLevel(), dragon, 0, -1, 0));
        h.succeedWhen(() -> h.assertTrue(anyBlock(h, IafBlockRegistry.DRAGON_ICE_SPIKES.get()), "Ice charge left no ice spikes"));
    }

    @GameTest(template = "platform", timeoutTicks = 200)
    public static void chargeBlastIsAnExplosion(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.idleFireDragon(h);
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        ExplosionWatcher watcher = new ExplosionWatcher(zombie);
        MinecraftForge.EVENT_BUS.register(watcher);
        dropCharge(h, new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), dragon, 0, -1, 0));
        h.succeedWhen(() -> {
            h.assertTrue(watcher.hit, "Charge explosion did not hurt the nearby zombie");
            MinecraftForge.EVENT_BUS.unregister(watcher);
        });
    }

    @BeforeBatch(batch = DISABLED_BATCH)
    public static void disableCharge(ServerLevel level) {
        BreathConfig.CHARGE_ENABLED.set(false);
    }

    @AfterBatch(batch = DISABLED_BATCH)
    public static void enableCharge(ServerLevel level) {
        BreathConfig.CHARGE_ENABLED.set(true);
    }

    /** With the option off, charges keep the Ice and Fire speed (0.21 on RLCraft Modern, 0.07 on the official mod) and size (0.9). */
    @GameTest(template = "platform", batch = DISABLED_BATCH)
    public static void disabledKeepsOriginalCharge(GameTestHelper h) {
        EntityDragonBase fire = BreathGameTests.idleFireDragon(h);
        EntityDragonCharge charge = new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), fire, 1, 0, 0);
        h.assertTrue(Math.abs(charge.xPower - (IafTestSupport.official() ? 0.07D : 0.21D)) < 1e-6, "Charge speed changed with the option off: " + charge.xPower);
        h.assertTrue(Math.abs(charge.getBbWidth() - 0.9F) < 1e-4, "Charge size changed with the option off: " + charge.getBbWidth());
        h.succeed();
    }

    /** Records whether an entity was hurt by an explosion. */
    public static final class ExplosionWatcher {
        private final Entity target;
        volatile boolean hit;

        ExplosionWatcher(Entity target) {
            this.target = target;
        }

        @SubscribeEvent
        public void onHurt(LivingAttackEvent event) {
            if (event.getEntity() == target && event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
                hit = true;
            }
        }
    }
}
