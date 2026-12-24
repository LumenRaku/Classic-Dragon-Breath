package lumenraku.classicdragonbreath.compat;

import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.block.DragonForgeType;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import com.github.alexthe666.iceandfire.integration.LycanitesCompat;
import com.github.alexthe666.iceandfire.item.blooded.BloodedDragonType;
import com.github.alexthe666.iceandfire.item.blooded.ItemBloodedArmor;
import lumenraku.classicdragonbreath.breath.BreathElement;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** Ice and Fire: RLCraft Modern. All values come from the Ice and Fire config. */
final class RlcraftCompat implements IafCompat {
    @Override
    public double blastDamageFactor(BreathElement element) {
        return switch (element) {
            case FIRE -> IafConfig.dragonFireExplosionDamage;
            case ICE -> IafConfig.dragonIceExplosionDamage;
            case LIGHTNING -> IafConfig.dragonLightningExplosionDamage;
        };
    }

    @Override
    public double chargeBlastDamageFactor() {
        return IafConfig.dragonChargeExplosionDamage;
    }

    @Override
    public boolean blocksRevert() {
        return IafConfig.dragonAffectedBlocksRevert;
    }

    @Override
    public BlockState lightningSand(BlockState sand) {
        return IafBlockRegistry.FULGURITE.get().defaultBlockState();
    }

    @Override
    public void heatForge(TileEntityDragonforgeInput forge, BreathElement element) {
        forge.onHitWithFlame(switch (element) {
            case FIRE -> DragonForgeType.FIRE;
            case ICE -> DragonForgeType.ICE;
            case LIGHTNING -> DragonForgeType.LIGHTNING;
        });
    }

    @Override
    public void fillBottle(Player player, EntityDragonBase dragon) {
        DragonUtils.fillBottleWithDragonBreath(player, dragon.dragonType);
    }

    @Override
    public void chooseNextAttack(EntityDragonBase dragon) {
        dragon.attackDecision = true;
    }

    @Override
    public boolean resistsEffect(LivingEntity living, BreathElement element) {
        return ItemBloodedArmor.hasFullArmorSet(living, switch (element) {
            case FIRE -> BloodedDragonType.DragonElement.FIRE;
            case ICE -> BloodedDragonType.DragonElement.ICE;
            case LIGHTNING -> BloodedDragonType.DragonElement.LIGHTNING;
        });
    }

    @Override
    public void shock(LivingEntity living, EntityDragonBase dragon) {
        if (IafConfig.lightningDragonKnockback) {
            living.knockback(0.3D, dragon.getX() - living.getX(), dragon.getZ() - living.getZ());
        }
        if (IafConfig.lightningDragonParalysis) {
            LycanitesCompat.applyParalysis(living, IafConfig.lightningDragonParalysisTicks);
        }
    }

    @Override
    public float chargeHitDamage(EntityDragonCharge charge, int stage) {
        return charge.getChargeDamage() > 0 ? charge.getChargeDamage() : charge.getDamage() * stage;
    }

    @Override
    public void setChargePower(EntityDragonCharge charge, double x, double y, double z) {
        charge.xPower = x;
        charge.yPower = y;
        charge.zPower = z;
    }
}
