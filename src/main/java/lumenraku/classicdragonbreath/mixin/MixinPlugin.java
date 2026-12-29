package lumenraku.classicdragonbreath.mixin;

import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.compat.IafVariant;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Logs which Ice and Fire classes the mixins were applied to.
 * Injections are optional (require = 0), so the target methods are checked afterwards and a warning is logged
 * for any that were missed. Those keep the original beam breath.
 */
public class MixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    /** Skips mixins for classes the installed Ice and Fire does not have, such as chain lightning. */
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !targetClassName.startsWith("com.github.alexthe666.iceandfire.") || IafVariant.hasIafClass(targetClassName);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        List<String> missing = unredirected(targetClass, expectedMethods(targetClassName));
        if (missing.isEmpty()) {
            ClassicDragonBreath.LOGGER.info("[classicdragonbreath] Mixin applied: {}", targetClassName);
        } else {
            ClassicDragonBreath.LOGGER.warn("[classicdragonbreath] Mixin partly failed for {}: {}. This part keeps the original Ice and Fire behavior (the Ice and Fire version may have changed)",
                    targetClassName, missing);
        }
    }

    /**
     * Methods that should be redirected in the target class. "a|b" means either name (development or runtime).
     * "method@handler" means the method must call a handler with that name, otherwise any cdb$redirect handler.
     */
    static List<String> expectedMethods(String targetClassName) {
        if (targetClassName.endsWith("ChainLightningRender")) {
            return List.of("spawnChainLightning");
        }
        if (targetClassName.endsWith("ChainLightningUtils")) {
            return List.of("createChainLightning");
        }
        if (targetClassName.endsWith("EntityDragonCharge")) {
            return List.of("onHit|m_6532_", "<init>");
        }
        if (targetClassName.endsWith("EntityDragonBase")) {
            return List.of("tryScorchTarget@cdb$redirectScorchBreath", "tryScorchTarget@cdb$redirectBreathSound");
        }
        if (targetClassName.endsWith("ParticleRenderType$5")) {
            return List.of("begin|m_6505_@cdb$openBatches", "end|m_6294_@cdb$flushBatches");
        }
        boolean ice = targetClassName.endsWith("EntityIceDragon");
        String attack = ice ? "shootIceAtMob" : "shootFireAtMob";
        List<String> methods = new ArrayList<>(List.of(attack + "@cdb$redirectAttackBreath", "riderShootFire@cdb$redirectRiderBreath",
                attack + "@cdb$redirectBreathSound", "riderShootFire@cdb$redirectBreathSound"));
        if (!ice) {
            // Ice dragons already fire charges at tick 15, as in 1.12.2.
            methods.add(attack + "@cdb$redirectChargeTick");
            methods.add("riderShootFire@cdb$redirectChargeTick");
        }
        return methods;
    }

    /** Entries whose method is missing or does not call our handler. */
    static List<String> unredirected(ClassNode targetClass, List<String> methodNames) {
        List<String> missing = new ArrayList<>();
        for (String name : methodNames) {
            int split = name.indexOf('@');
            String handler = split < 0 ? "cdb$redirect" : name.substring(split + 1);
            String methodPart = split < 0 ? name : name.substring(0, split);
            List<String> aliases = List.of(methodPart.split(java.util.regex.Pattern.quote("|")));
            boolean redirected = false;
            for (MethodNode method : targetClass.methods) {
                if (!aliases.contains(method.name)) {
                    continue;
                }
                for (AbstractInsnNode insn : method.instructions) {
                    if (insn instanceof MethodInsnNode call && call.name.contains(handler)) {
                        redirected = true;
                        break;
                    }
                }
            }
            if (!redirected) {
                missing.add(name);
            }
        }
        return missing;
    }
}
