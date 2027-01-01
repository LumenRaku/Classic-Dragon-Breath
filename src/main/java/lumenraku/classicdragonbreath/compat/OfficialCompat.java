package lumenraku.classicdragonbreath.compat;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.IafDragonDestructionManager;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.block.state.BlockState;

/** Official Ice and Fire: Dragons. It lacks the 1.12.2 RLCraft options, so this uses the [official] config section. */
final class OfficialCompat implements IafCompat {
    @Override
    public double blastDamageFactor(BreathElement element) {
        return element == BreathElement.LIGHTNING ? BreathConfig.OFFICIAL_LIGHTNING_BLAST_DAMAGE.get()
                : BreathConfig.OFFICIAL_ICE_BLAST_DAMAGE.get();
    }

    @Override
    public double chargeBlastDamageFactor() {
        return BreathConfig.OFFICIAL_CHARGE_BLAST_DAMAGE.get();
    }

    @Override
    public boolean blocksRevert() {
        return BreathConfig.OFFICIAL_BLOCKS_REVERT.get();
    }

    /** There is no fulgurite, so this follows the official lightning rules. */
    @Override
    public BlockState lightningSand(BlockState sand) {
        return IafDragonDestructionManager.transformBlockLightning(sand);
    }

    @Override
    public void heatForge(TileEntityDragonforgeInput forge, BreathElement element) {
        forge.onHitWithFlame();
    }

    /** The official mod has no bottled dragon breath. */
    @Override
    public void fillBottle(Player player, EntityDragonBase dragon) {
    }

    @Override
    public void chooseNextAttack(EntityDragonBase dragon) {
        dragon.randomizeAttacks();
    }

    /** The official mod has no blooded armor. */
    @Override
    public boolean resistsEffect(LivingEntity living, BreathElement element) {
        return false;
    }

    @Override
    public void knockBack(LivingEntity living, EntityDragonBase dragon) {
        if (BreathConfig.OFFICIAL_LIGHTNING_KNOCKBACK.get()) {
            living.knockback(0.3D, dragon.getX() - living.getX(), dragon.getZ() - living.getZ());
        }
    }

    @Override
    public float chargeHitDamage(EntityDragonCharge charge, int stage) {
        return charge.getDamage() * stage;
    }

    /** Official charges are vanilla fireballs with vanilla acceleration fields. The RLCraft ones have their own. */
    @Override
    public void setChargePower(EntityDragonCharge charge, double x, double y, double z) {
        AbstractHurtingProjectile projectile = (AbstractHurtingProjectile) (Entity) charge;
        projectile.xPower = x;
        projectile.yPower = y;
        projectile.zPower = z;
    }
}
