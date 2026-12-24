package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.api.ChainLightningUtils;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.EntityDragonFireCharge;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.BreathShooter;
import lumenraku.classicdragonbreath.breath.ClassicBlockRules;
import lumenraku.classicdragonbreath.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.function.Supplier;

/** 1.12.2 block changes, the breath sound of each shot, and charge size by age. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class ClassicRuleGameTests {

    private static void expect(GameTestHelper h, BreathElement element, Block from, Block to) {
        Block got = ClassicBlockRules.transform(element, from.defaultBlockState()).getBlock();
        h.assertTrue(got == to, element + ": " + from + " -> " + got + " (expected: " + to + ")");
    }

    @GameTest(template = "platform")
    public static void fireRulesMatch112(GameTestHelper h) {
        expect(h, BreathElement.FIRE, Blocks.WATER, Blocks.AIR);
        expect(h, BreathElement.FIRE, Blocks.OAK_LEAVES, Blocks.AIR);
        expect(h, BreathElement.FIRE, Blocks.OAK_FENCE, IafBlockRegistry.ASH.get());
        expect(h, BreathElement.FIRE, Blocks.STONE_BRICKS, IafBlockRegistry.CHARRED_STONE.get());
        expect(h, BreathElement.FIRE, Blocks.MOSSY_COBBLESTONE, IafBlockRegistry.CHARRED_COBBLESTONE.get());
        expect(h, BreathElement.FIRE, Blocks.COARSE_DIRT, IafBlockRegistry.CHARRED_DIRT.get());
        expect(h, BreathElement.FIRE, Blocks.GRASS_BLOCK, IafBlockRegistry.CHARRED_GRASS.get());
        expect(h, BreathElement.FIRE, Blocks.DIRT_PATH, IafBlockRegistry.CHARRED_DIRT_PATH.get());
        expect(h, BreathElement.FIRE, Blocks.GRAVEL, IafBlockRegistry.CHARRED_GRAVEL.get());
        expect(h, BreathElement.FIRE, Blocks.POPPY, Blocks.POPPY);
        expect(h, BreathElement.FIRE, Blocks.SAND, Blocks.SAND);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void iceRulesMatch112(GameTestHelper h) {
        expect(h, BreathElement.ICE, Blocks.WATER, Blocks.ICE);
        expect(h, BreathElement.ICE, Blocks.OAK_PLANKS, IafBlockRegistry.FROZEN_SPLINTERS.get());
        expect(h, BreathElement.ICE, Blocks.IRON_ORE, IafBlockRegistry.FROZEN_STONE.get());
        expect(h, BreathElement.ICE, Blocks.COBBLESTONE, IafBlockRegistry.FROZEN_COBBLESTONE.get());
        expect(h, BreathElement.ICE, Blocks.SNOW, Blocks.SNOW);
        expect(h, BreathElement.ICE, Blocks.POPPY, Blocks.POPPY);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void lightningRulesMatch112(GameTestHelper h) {
        expect(h, BreathElement.LIGHTNING, Blocks.SAND, IafTestSupport.lightningSand());
        expect(h, BreathElement.LIGHTNING, Blocks.WATER, Blocks.AIR);
        expect(h, BreathElement.LIGHTNING, Blocks.GRASS_BLOCK, IafBlockRegistry.CRACKLED_GRASS.get());
        expect(h, BreathElement.LIGHTNING, Blocks.OAK_LOG, IafBlockRegistry.ASH.get());
        expect(h, BreathElement.LIGHTNING, Blocks.ANDESITE, IafBlockRegistry.CRACKLED_STONE.get());
        h.succeed();
    }

    /** 1.12.2 plays the breath sound for every shot. */
    @GameTest(template = "platform")
    public static void shooterPlaysSoundPerShot(GameTestHelper h) {
        EntityDragonBase dragon = BreathGameTests.stageTwoDragon(h, IafEntityRegistry.ICE_DRAGON.get(), new BlockPos(1, 5, 1));
        SoundCounter counter = new SoundCounter(ModSounds.ICE_BREATH.get(), dragon::getHeadPosition);
        MinecraftForge.EVENT_BUS.register(counter);
        try {
            Vec3 target = h.absoluteVec(new Vec3(12.5, 3, 12.5));
            dragon.tickCount = 9;
            BreathShooter.fireAt(dragon, target);
            h.assertTrue(counter.count == 1, "Expected one breath sound per shot: " + counter.count);
            dragon.tickCount = 10;
            BreathShooter.fireAt(dragon, target);
            h.assertTrue(counter.count == 1, "Sound played on a tick without a shot: " + counter.count);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(counter);
        }
        h.succeed();
    }

    /** 1.12.2 charge size: 0.4 for babies, 1.3 from stage 4, 0.8 otherwise. */
    @GameTest(template = "platform")
    public static void chargeSizeFollowsAge(GameTestHelper h) {
        EntityDragonBase adult = BreathGameTests.idleFireDragon(h);
        EntityDragonBase young = BreathGameTests.stageTwoDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(13, 5, 1));
        EntityDragonBase baby = h.spawnWithNoFreeWill(IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 5, 13));
        baby.growDragon(1);
        h.assertTrue(baby.isBaby(), "Dragon is not a baby");
        expectWidth(h, adult, 1.3F);
        expectWidth(h, young, 0.8F);
        expectWidth(h, baby, 0.4F);
        h.succeed();
    }

    static void expectWidth(GameTestHelper h, EntityDragonBase dragon, float width) {
        EntityDragonCharge charge = new EntityDragonFireCharge(IafEntityRegistry.FIRE_DRAGON_CHARGE.get(), h.getLevel(), dragon, 1, 0, 0);
        h.assertTrue(Math.abs(charge.getBbWidth() - width) < 1e-4, "Charge size " + charge.getBbWidth() + " (expected: " + width + ")");
    }

    /** Counts ice breath sounds played at the dragon. */
    /** 1.12.2 chain lightning plays the Ice and Fire lightning sound at volume 1.0 at the first target. */
    @GameTest(template = "platform")
    public static void chainLightningPlaysClassicStrike(GameTestHelper h) {
        if (IafTestSupport.official()) { // There is no chain lightning. Weapons summon a vanilla lightning bolt.
            h.succeed();
            return;
        }
        Zombie target = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 2, 5));
        Pig attacker = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 1));
        SoundCounter classic = new SoundCounter(ModSounds.LIGHTNING_STRIKE.get(), target::position);
        SoundCounter vanilla = new SoundCounter(SoundEvents.LIGHTNING_BOLT_IMPACT, target::position);
        MinecraftForge.EVENT_BUS.register(classic);
        MinecraftForge.EVENT_BUS.register(vanilla);
        try {
            ChainLightningUtils.createChainLightning(h.getLevel(), target, attacker, 1.0F, false);
            h.assertTrue(classic.count == 1, "Expected one classic lightning sound: " + classic.count);
            h.assertTrue(classic.volume == 1.0F, "Classic lightning sound volume is not 1.0: " + classic.volume);
            h.assertTrue(vanilla.count == 0, "Vanilla lightning impact sound played: " + vanilla.count);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(classic);
            MinecraftForge.EVENT_BUS.unregister(vanilla);
        }
        h.succeed();
    }

    public static final class SoundCounter {
        private final SoundEvent sound;
        private final Supplier<Vec3> where;
        volatile int count;
        volatile float volume;

        SoundCounter(SoundEvent sound, Supplier<Vec3> where) {
            this.sound = sound;
            this.where = where;
        }

        @SubscribeEvent
        public void onSound(PlayLevelSoundEvent.AtPosition event) {
            if (event.getSound() != null && event.getSound().get() == sound
                    && event.getPosition().distanceToSqr(where.get()) < 1.0D) {
                count++;
                volume = event.getOriginalVolume();
            }
        }
    }
}
