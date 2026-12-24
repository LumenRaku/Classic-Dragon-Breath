package lumenraku.classicdragonbreath.compat;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import lumenraku.classicdragonbreath.breath.BreathElement;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Differences between Ice and Fire: RLCraft Modern and the official Ice and Fire: Dragons.
 * Anything that only exists in one of them belongs in an implementation of this interface.
 */
public interface IafCompat {
    static IafCompat get() {
        return IafCompatHolder.INSTANCE;
    }

    /** Damage factor of ice and lightning breath blasts (7 in 1.12.2). */
    double blastDamageFactor(BreathElement element);

    /** Damage factor of charge explosions (7 in 1.12.2). */
    double chargeBlastDamageFactor();

    /** Whether charred, frozen and crackled blocks turn back over time. */
    boolean blocksRevert();

    /** What sand turns into when hit by lightning under the 1.12.2 rules. */
    BlockState lightningSand(BlockState sand);

    void heatForge(TileEntityDragonforgeInput forge, BreathElement element);

    /** Fills an empty bottle held by the player with dragon breath. */
    void fillBottle(Player player, EntityDragonBase dragon);

    /** Lets the dragon pick a new attack after a kill. */
    void chooseNextAttack(EntityDragonBase dragon);

    /** Whether worn armor blocks the freeze, knockback or paralysis of this element. */
    boolean resistsEffect(LivingEntity living, BreathElement element);

    /** Knockback and paralysis from a lightning blast. */
    void shock(LivingEntity living, EntityDragonBase dragon);

    /** Damage of a direct hit with a fire charge. */
    float chargeHitDamage(EntityDragonCharge charge, int stage);

    void setChargePower(EntityDragonCharge charge, double x, double y, double z);
}
