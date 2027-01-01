package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonFireCharge;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.ClassicBlockRules;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.config.BreathConfig;
import com.github.alexthe666.iceandfire.block.BlockReturningState;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Tests that only matter with the official Ice and Fire: Dragons. They pass right away on RLCraft Modern. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class OfficialGameTests {
    private static final String BATCH = "cdb_official";

    /** Values missing from the official mod come from the [official] config section. */
    @GameTest(template = "platform", batch = BATCH)
    public static void officialUsesOwnSettings(GameTestHelper h) {
        if (IafTestSupport.official()) {
            BreathConfig.OFFICIAL_BLOCKS_REVERT.set(false);
            BreathConfig.OFFICIAL_ICE_BLAST_DAMAGE.set(0.0D);
            try {
                h.assertTrue(!ClassicBlockRules.transform(BreathElement.FIRE, Blocks.STONE.defaultBlockState())
                        .getValue(BlockReturningState.REVERTS), "Block still reverts with affectedBlocksRevert=false");
                h.assertTrue(IafCompat.get().blastDamageFactor(BreathElement.ICE) == 0.0D, "iceExplosionDamage was not applied");
                h.assertTrue(IafCompat.get().blastDamageFactor(BreathElement.LIGHTNING) == 7.0D, "Lightning factor followed the ice option");
            } finally {
                BreathConfig.OFFICIAL_BLOCKS_REVERT.set(true);
                BreathConfig.OFFICIAL_ICE_BLAST_DAMAGE.set(7.0D);
            }
        }
        h.succeed();
    }

    /** Lightning knocks entities away from the dragon. With the option off, only the push of the blast remains. */
    @GameTest(template = "platform", batch = BATCH)
    public static void officialLightningKnocksBack(GameTestHelper h) {
        if (IafTestSupport.official()) {
            EntityDragonBase dragon = BreathGameTests.stageFourDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), new BlockPos(1, 7, 1));
            Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 10));
            IafCompat.get().knockBack(zombie, dragon);
            h.assertTrue(zombie.getDeltaMovement().x > 0 && zombie.getDeltaMovement().z > 0,
                    "Not pushed away from the dragon: " + zombie.getDeltaMovement());
        }
        h.succeed();
    }

    /** Fire charge direct hit = official charge damage x stage. */
    @GameTest(template = "platform", batch = BATCH)
    public static void officialChargeDamageScalesWithStage(GameTestHelper h) {
        if (IafTestSupport.official()) {
            EntityDragonBase dragon = BreathGameTests.idleFireDragon(h);
            EntityDragonCharge charge = new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), dragon, 1, 0, 0);
            float damage = IafCompat.get().chargeHitDamage(charge, 4);
            h.assertTrue(damage > 0 && damage == charge.getDamage() * 4, "Wrong direct hit damage: " + damage);
        }
        h.succeed();
    }

    /** Choosing the next attack after a kill must not crash. The official mod has no attackDecision field. */
    @GameTest(template = "platform", batch = BATCH)
    public static void killingBlastDoesNotCrash(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 7, 1));
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        zombie.setHealth(0.5F);
        ClassicDragonExplosion.explode(h.getLevel(), dragon, BreathElement.ICE, h.absoluteVec(new Vec3(8.5D, 2.0D, 8.5D)), 5F);
        h.assertTrue(!zombie.isAlive(), "Zombie with 0.5 health survived the blast");
        h.succeed();
    }

    /** Heating a dragon forge input must not crash. */
    @GameTest(template = "platform", batch = BATCH)
    public static void blastHeatsForgeInput(GameTestHelper h) {
        BlockPos at = new BlockPos(8, 2, 8);
        h.setBlock(at, com.github.alexthe666.iceandfire.block.IafBlockRegistry.DRAGONFORGE_FIRE_INPUT.get());
        h.assertTrue(h.getBlockEntity(at) instanceof com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput,
                "Missing forge input block entity");
        ClassicDragonExplosion.explode(h.getLevel(), BreathGameTests.idleFireDragon(h), BreathElement.FIRE,
                h.absoluteVec(new Vec3(8.5D, 3.5D, 8.5D)), 5F);
        h.succeed();
    }
}
