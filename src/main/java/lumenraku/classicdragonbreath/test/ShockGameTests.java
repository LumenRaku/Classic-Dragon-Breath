package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** The Shocked effect of lightning blasts. Checked only when run with -Papothecary; otherwise no effect may be applied. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class ShockGameTests {
    @GameTest(template = "platform", batch = "cdb_shock")
    public static void lightningBlastShocks(GameTestHelper h) {
        BreathConfig.LIGHTNING_SHOCK.set(true);
        Zombie zombie = blast(h, BreathElement.LIGHTNING);
        if (!ModList.get().isLoaded("apothecary")) {
            h.assertTrue(zombie.getActiveEffects().isEmpty(), "Effect applied without Apothecary: " + zombie.getActiveEffects());
            h.succeed();
            return;
        }
        MobEffect shocked = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("apothecary", "shocked"));
        MobEffectInstance effect = zombie.getEffect(shocked);
        h.assertTrue(effect != null, "Not shocked");
        h.assertTrue(effect.getDuration() == 10 && effect.getAmplifier() == 0, "Wrong shock duration or level: " + effect);
        h.assertTrue(zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) < zombie.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) * 0.75D,
                "Not slowed: " + zombie.getAttributeValue(Attributes.MOVEMENT_SPEED));
        h.assertTrue(blast(h, BreathElement.ICE).getEffect(shocked) == null, "Ice blast applied shock");
        h.succeed();
    }

    @GameTest(template = "platform", batch = "cdb_shock_off")
    public static void shockCanBeTurnedOff(GameTestHelper h) {
        BreathConfig.LIGHTNING_SHOCK.set(false);
        try {
            Zombie zombie = blast(h, BreathElement.LIGHTNING);
            h.assertTrue(zombie.getActiveEffects().isEmpty(), "Effect applied with lightningShock=false: " + zombie.getActiveEffects());
        } finally {
            BreathConfig.LIGHTNING_SHOCK.set(true);
        }
        h.succeed();
    }

    private static Zombie blast(GameTestHelper h, BreathElement element) {
        BlockPos at = new BlockPos(1, 7, 1);
        EntityDragonBase dragon = element == BreathElement.ICE
                ? BreathGameTests.stageFourDragon(h, IafEntityRegistry.ICE_DRAGON.get(), at)
                : BreathGameTests.stageFourDragon(h, IafEntityRegistry.LIGHTNING_DRAGON.get(), at);
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(10, 2, 8));
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        zombie.setHealth(1000);
        float before = zombie.getHealth();
        ClassicDragonExplosion.explode(h.getLevel(), dragon, element, h.absoluteVec(new Vec3(8.5D, 2.0D, 8.5D)), 5F);
        h.assertTrue(zombie.getHealth() < before, "Zombie not hit by the blast");
        return zombie;
    }
}
