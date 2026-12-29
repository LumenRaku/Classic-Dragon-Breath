package lumenraku.classicdragonbreath.mixin;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MixinPluginTest {
    private static MethodNode method(String name, String calls) {
        MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC, name, "()V", null, null);
        m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "Owner", calls, "(DDDI)V"));
        return m;
    }

    private static ClassNode classWith(MethodNode... methods) {
        ClassNode c = new ClassNode();
        c.methods.addAll(List.of(methods));
        return c;
    }

    @Test
    void redirectedMethodsAreNotReported() {
        ClassNode c = classWith(method("shootFireAtMob", "redirect$abc000$cdb$redirectAttackBreath"),
                method("riderShootFire", "redirect$abc001$cdb$redirectRiderBreath"));
        assertEquals(List.of(), MixinPlugin.unredirected(c, List.of("shootFireAtMob", "riderShootFire")));
    }

    @Test
    void methodStillCallingTheBeamIsReported() {
        ClassNode c = classWith(method("shootFireAtMob", "redirect$abc000$cdb$redirectAttackBreath"),
                method("riderShootFire", "stimulateFire"));
        assertEquals(List.of("riderShootFire"), MixinPlugin.unredirected(c, List.of("shootFireAtMob", "riderShootFire")));
    }

    @Test
    void renamedOrMissingMethodIsReported() {
        ClassNode c = classWith(method("riderShootFire", "redirect$abc001$cdb$redirectRiderBreath"));
        assertEquals(List.of("shootFireAtMob"), MixinPlugin.unredirected(c, List.of("shootFireAtMob", "riderShootFire")));
    }

    @Test
    void dragonsExpectBreathSoundAndChargeTick() {
        assertEquals(List.of("shootIceAtMob@cdb$redirectAttackBreath", "riderShootFire@cdb$redirectRiderBreath",
                        "shootIceAtMob@cdb$redirectBreathSound", "riderShootFire@cdb$redirectBreathSound"),
                MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.entity.EntityIceDragon"));
        assertEquals(List.of("shootFireAtMob@cdb$redirectAttackBreath", "riderShootFire@cdb$redirectRiderBreath",
                        "shootFireAtMob@cdb$redirectBreathSound", "riderShootFire@cdb$redirectBreathSound",
                        "shootFireAtMob@cdb$redirectChargeTick", "riderShootFire@cdb$redirectChargeTick"),
                MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.entity.EntityLightningDragon"));
    }

    @Test
    void minecraftClassesAreNotSkippedAsMissingIceAndFireClasses() {
        String particleType = "net.minecraft.client.particle.ParticleRenderType$5";
        assertTrue(new MixinPlugin().shouldApplyMixin(particleType, "ParticleBatchMixin"));
        assertEquals(List.of("begin|m_6505_@cdb$openBatches", "end|m_6294_@cdb$flushBatches"), MixinPlugin.expectedMethods(particleType));
    }

    @Test
    void namedHandlerMustBeCalled() {
        ClassNode c = classWith(method("shootFireAtMob", "redirect$abc000$cdb$redirectAttackBreath"));
        assertEquals(List.of("shootFireAtMob@cdb$redirectBreathSound"),
                MixinPlugin.unredirected(c, List.of("shootFireAtMob", "shootFireAtMob@cdb$redirectBreathSound")));
    }

    @Test
    void chargeExpectsImpactAndConstructor() {
        assertEquals(List.of("onHit|m_6532_", "<init>"), MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.entity.EntityDragonCharge"));
    }

    @Test
    void weaponChainLightningExpectsSpawn() {
        assertEquals(List.of("spawnChainLightning"), MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.client.render.ChainLightningRender"));
    }

    @Test
    void productionNameCountsAsTheSameMethod() {
        ClassNode c = classWith(method("m_6532_", "handler$abc000$cdb$redirectChargeImpact"),
                method("<init>", "handler$abc001$cdb$redirectChargeSpeed"));
        assertEquals(List.of(), MixinPlugin.unredirected(c, List.of("onHit|m_6532_", "<init>")));
    }

    @Test
    void chainLightningSoundExpectsCreate() {
        assertEquals(List.of("createChainLightning"), MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.api.ChainLightningUtils"));
    }

    @Test
    void flyingScorchBreathIsChecked() {
        assertEquals(List.of("tryScorchTarget@cdb$redirectScorchBreath", "tryScorchTarget@cdb$redirectBreathSound"),
                MixinPlugin.expectedMethods("com.github.alexthe666.iceandfire.entity.EntityDragonBase"));
    }
}
