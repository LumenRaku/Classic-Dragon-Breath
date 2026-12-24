package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafDragonDestructionManager;
import com.github.alexthe666.iceandfire.misc.IafDamageRegistry;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.sound.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Breath element. Uses Ice and Fire damage types; block changes follow the 1.12.2 or the Ice and Fire rules. */
public enum BreathElement {
    FIRE,
    ICE,
    LIGHTNING;

    /** The dragon's element, or null for others such as gold dragons. */
    public static @Nullable BreathElement of(EntityDragonBase dragon) {
        DragonType type = dragon.dragonType;
        if (type == DragonType.FIRE) {
            return FIRE;
        } else if (type == DragonType.ICE) {
            return ICE;
        } else if (type == DragonType.LIGHTNING) {
            return LIGHTNING;
        }
        return null;
    }

    /** Damage of a direct hit. The attacker is the riding player if there is one, otherwise the dragon. */
    public DamageSource damageSource(Entity projectile, EntityDragonBase dragon) {
        Player rider = dragon.getRidingPlayer();
        Entity attacker = rider != null ? rider : dragon;
        return switch (this) {
            case FIRE -> IafDamageRegistry.causeIndirectDragonFireDamage(projectile, attacker);
            case ICE -> IafDamageRegistry.causeIndirectDragonIceDamage(projectile, attacker);
            case LIGHTNING -> IafDamageRegistry.causeIndirectDragonLightningDamage(projectile, attacker);
        };
    }

    /** Block change rule: 1.12.2 or Ice and Fire 1.20, depending on the config. */
    public BlockState transform(BlockState in) {
        if (BreathConfig.CLASSIC_BLOCK_RULES.get()) {
            return ClassicBlockRules.transform(this, in);
        }
        return switch (this) {
            case FIRE -> IafDragonDestructionManager.transformBlockFire(in);
            case ICE -> IafDragonDestructionManager.transformBlockIce(in);
            case LIGHTNING -> IafDragonDestructionManager.transformBlockLightning(in);
        };
    }

    /** Direct hit damage. The 1.12.2 lightning projectile ends right after its blast, so it has none. */
    public double directDamage() {
        return switch (this) {
            case FIRE -> BreathConfig.FIRE_DAMAGE.get();
            case ICE -> BreathConfig.ICE_DAMAGE.get();
            case LIGHTNING -> 0.0D;
        };
    }

    /** Blast damage. The attacker is the riding player if there is one, otherwise the dragon. */
    public DamageSource blastDamageSource(EntityDragonBase dragon) {
        Player rider = dragon.getRidingPlayer();
        Entity attacker = rider != null ? rider : dragon;
        return switch (this) {
            case FIRE -> IafDamageRegistry.causeDragonFireDamage(attacker);
            case ICE -> IafDamageRegistry.causeDragonIceDamage(attacker);
            case LIGHTNING -> IafDamageRegistry.causeDragonLightningDamage(attacker);
        };
    }

    /** Breath sound with the original 1.12.2 stereo file. The 1.20 files only keep the left channel. */
    public SoundEvent breathSound() {
        return switch (this) {
            case FIRE -> ModSounds.FIRE_BREATH.get();
            case ICE -> ModSounds.ICE_BREATH.get();
            case LIGHTNING -> ModSounds.LIGHTNING_BREATH.get();
        };
    }
}
