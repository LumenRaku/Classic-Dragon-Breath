package lumenraku.classicdragonbreath.entity;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonPart;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import lumenraku.classicdragonbreath.breath.BreathElement;
import lumenraku.classicdragonbreath.breath.BreathMath;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.config.BreathConfig;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Port of the 1.12.2 RLCraft EntityDragonFire / EntityDragonIce / EntityDragonLightning.
 * An invisible projectile that leaves a particle trail and makes an elemental blast where it hits.
 */
public abstract class DragonBreathProjectile extends AbstractHurtingProjectile {
    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(DragonBreathProjectile.class, EntityDataSerializers.FLOAT);
    /** 1.12 rule: ignores the shooter's side for this many ticks. The dragon and its parts are always ignored. */
    private static final int SHOOTER_GRACE_TICKS = 25;

    protected DragonBreathProjectile(EntityType<? extends DragonBreathProjectile> type, Level level) {
        super(type, level);
    }

    public abstract BreathElement element();

    /** Sets the shooter, start position and acceleration (from BreathMath.acceleration). */
    public void setup(EntityDragonBase dragon, Vec3 from, double[] accel) {
        this.setOwner(dragon);
        this.moveTo(from.x, from.y, from.z, this.getYRot(), this.getXRot());
        this.setDeltaMovement(Vec3.ZERO);
        this.xPower = accel[0];
        this.yPower = accel[1];
        this.zPower = accel[2];
    }

    public void setSize(float size) {
        this.entityData.set(SIZE, size);
        this.refreshDimensions();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SIZE, 0.5F);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        float size = this.entityData.get(SIZE);
        return EntityDimensions.scalable(size, size);
    }

    protected @Nullable EntityDragonBase dragon() {
        return this.getOwner() instanceof EntityDragonBase dragon ? dragon : null;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            if (this.tickCount > BreathConfig.PROJECTILE_LIFETIME_TICKS.get() || this.isInWater()) {
                this.discard();
                return;
            }
        } else {
            spawnTrail();
        }
        super.tick();
    }

    /** Spawns the element's particles, every client tick. */
    protected abstract void spawnTrail();

    @Override
    protected boolean canHitEntity(@NotNull Entity target) {
        if (target instanceof DragonBreathProjectile) {
            return false;
        }
        EntityDragonBase dragon = dragon();
        if (dragon != null) {
            // A part's getParent() scans all entities on the client, so compare the parent UUID instead.
            if (target == dragon || target instanceof EntityDragonPart part && dragon.getUUID().equals(part.getParentId())) {
                return false;
            }
            if (this.tickCount < SHOOTER_GRACE_TICKS && dragon.hasPassenger(target)) {
                return false;
            }
        }
        return super.canHitEntity(target);
    }

    @Override
    protected void onHit(@NotNull HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        EntityDragonBase dragon = dragon();
        Entity target = result.getEntity();
        if (dragon == null) {
            return;
        }
        // Hits on the owner, their pets and the dragon's passengers do nothing.
        if (target instanceof LivingEntity living && dragon.isOwnedBy(living)
                || target instanceof TamableAnimal tamable && DragonUtils.hasSameOwner(tamable, dragon)
                || dragon.hasPassenger(target)) {
            return;
        }
        explodeHere(dragon);
        // The 1.12.2 lightning projectile only deals damage through its blast.
        if (element() == BreathElement.LIGHTNING) {
            return;
        }
        DamageSource source = element().damageSource(this, dragon);
        target.hurt(source, (float) element().directDamage());
        if (target instanceof LivingEntity living) {
            applyElementEffect(living, dragon);
            if (living instanceof Player player) {
                IafCompat.get().fillBottle(player, dragon);
            }
            if (!living.isAlive()) {
                IafCompat.get().chooseNextAttack(dragon);
            }
        }
    }

    @Override
    protected void onHitBlock(@NotNull net.minecraft.world.phys.BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide) {
            return;
        }
        EntityDragonBase dragon = dragon();
        if (dragon != null) {
            explodeHere(dragon);
        }
    }

    private void explodeHere(EntityDragonBase dragon) {
        if (this.level() instanceof ServerLevel server) {
            float power = BreathMath.explosionPower(dragon.getDragonStage(), BreathConfig.EXPLOSION_POWER_PER_STAGE.get());
            ClassicDragonExplosion.explode(server, dragon, element(), this.position(), power);
        }
    }

    private void applyElementEffect(LivingEntity living, EntityDragonBase dragon) {
        switch (element()) {
            case FIRE -> living.setSecondsOnFire(5);
            case ICE -> EntityDataProvider.getCapability(living)
                    .ifPresent(data -> data.frozenData.setFrozen(living, 200));
            default -> {
            }
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return false;
    }
}
