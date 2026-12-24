package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import lumenraku.classicdragonbreath.compat.IafVariant;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;

/** Helpers for running the same tests on RLCraft Modern and the official mod. */
final class IafTestSupport {
    private IafTestSupport() {
    }

    static boolean official() {
        return IafVariant.current() == IafVariant.OFFICIAL;
    }

    /** Makes the dragon choose ground breath. The official field does not exist at compile time, so it is set by reflection. */
    static void forceBreath(EntityDragonBase dragon) {
        if (!official()) {
            dragon.attackDecision = false;
            return;
        }
        try {
            EntityDragonBase.class.getField("usingGroundAttack").setBoolean(dragon, true);
            Field attack = EntityDragonBase.class.getField("groundAttack");
            for (Object choice : attack.getType().getEnumConstants()) {
                if (choice.toString().equals("FIRE")) {
                    attack.set(dragon, choice);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** What lightning turns sand into. The official mod has no fulgurite, so it stays sand. */
    static Block lightningSand() {
        return official() ? Blocks.SAND : IafBlockRegistry.FULGURITE.get();
    }
}
