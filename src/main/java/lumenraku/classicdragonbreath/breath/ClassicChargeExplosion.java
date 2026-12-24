package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.api.event.DragonFireDamageWorldEvent;
import com.github.alexthe666.iceandfire.block.IDragonProof;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.network.BreathNetwork;
import lumenraku.classicdragonbreath.network.ExplosionParticlesPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Port of the 1.12.2 FireChargeExplosion, the block-breaking explosion where a charge hits.
 * Uses the vanilla damage formula with a configurable factor in place of 7, and one third for the owner's side.
 * The controlling rider takes no damage or knockback. Fire leaves flames, ice leaves snow and ice spikes.
 */
public final class ClassicChargeExplosion {
    private ClassicChargeExplosion() {
    }

    public static void explode(ServerLevel level, EntityDragonBase dragon, BreathElement element, Vec3 center, float size) {
        RandomSource random = level.getRandom();
        boolean griefing = ForgeEventFactory.getMobGriefingEvent(level, dragon) && DragonUtils.canGrief(dragon)
                && !MinecraftForge.EVENT_BUS.post(new DragonFireDamageWorldEvent(dragon, center.x, center.y, center.z));
        Explosion explosion = new Explosion(level, dragon, null, null, center.x, center.y, center.z, size, false,
                Explosion.BlockInteraction.DESTROY_WITH_DECAY);

        List<BlockPos> affected = griefing ? collectBlocks(level, dragon, explosion, center, size) : List.of();
        hurtEntities(level, dragon, explosion, center, size);

        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0F,
                (1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F) * 0.7F);
        level.sendParticles(size >= 2.0F ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION,
                center.x, center.y, center.z, 1, 0, 0, 0, 0);
        if (affected.isEmpty()) {
            return;
        }

        FloatArrayList particles = new FloatArrayList();
        for (BlockPos pos : affected) {
            if (random.nextFloat() > 0.9F) {
                // 1.12: starts halfway between the block and the center, and flies outward.
                double x = pos.getX() + random.nextFloat();
                double y = pos.getY() + random.nextFloat();
                double z = pos.getZ() + random.nextFloat();
                double[] v = BreathMath.explosionParticleVelocity(x - center.x, y - center.y, z - center.z, size,
                        random.nextFloat(), random.nextFloat());
                ClassicDragonExplosion.addParticle(particles, (x + center.x) / 2, (y + center.y) / 2, (z + center.z) / 2, v);
            }
        }
        if (!particles.isEmpty()) {
            BreathNetwork.sendExplosionParticles(level, center, new ExplosionParticlesPacket(element, true, particles.toFloatArray()));
        }

        // Vanilla cleanup: only destroys breakable blocks. DESTROY_WITH_DECAY drops items with a chance of 1 / size, as in 1.12.
        for (BlockPos pos : affected) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !(state.getBlock() instanceof IDragonProof) && DragonUtils.canDragonBreak(state, dragon)) {
                explosion.getToBlow().add(pos);
            }
        }
        explosion.finalizeExplosion(false);

        if (element == BreathElement.LIGHTNING) {
            return;
        }
        for (BlockPos pos : affected) {
            if (random.nextInt(3) == 0 && level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())) {
                BlockState placed = element == BreathElement.FIRE ? Blocks.FIRE.defaultBlockState()
                        : random.nextBoolean() ? Blocks.SNOW.defaultBlockState() : IafBlockRegistry.DRAGON_ICE_SPIKES.get().defaultBlockState();
                level.setBlockAndUpdate(pos, placed);
            }
        }
    }

    /** Rays of the 1.12.2 doExplosionA, in the same directions as vanilla. Includes air, where fire or snow can be placed. */
    static List<BlockPos> collectBlocks(ServerLevel level, EntityDragonBase dragon, Explosion explosion, Vec3 center, float size) {
        RandomSource random = level.getRandom();
        Map<BlockPos, Float> resistanceMap = new HashMap<>();
        Set<BlockPos> affected = new LinkedHashSet<>();
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
        for (int j = 0; j < 16; ++j) {
            for (int k = 0; k < 16; ++k) {
                for (int l = 0; l < 16; ++l) {
                    if (j != 0 && j != 15 && k != 0 && k != 15 && l != 0 && l != 15) {
                        continue;
                    }
                    double dx = j / 15.0F * 2.0F - 1.0F;
                    double dy = k / 15.0F * 2.0F - 1.0F;
                    double dz = l / 15.0F * 2.0F - 1.0F;
                    double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    dx /= length;
                    dy /= length;
                    dz /= length;
                    float power = size * (0.7F + random.nextFloat() * 0.6F);
                    double x = center.x;
                    double y = center.y;
                    double z = center.z;
                    for (; power > 0.0F; power -= 0.22500001F) {
                        mutPos.set(x, y, z);
                        if (!level.isInWorldBounds(mutPos)) {
                            break;
                        }
                        Float resistance = resistanceMap.get(mutPos);
                        if (resistance == null) {
                            BlockState state = level.getBlockState(mutPos);
                            FluidState fluid = level.getFluidState(mutPos);
                            if (state.isAir() && fluid.isEmpty()) {
                                resistance = 0.0F;
                            } else {
                                float r = Math.max(state.getExplosionResistance(level, mutPos, explosion), fluid.getExplosionResistance(level, mutPos, explosion));
                                r = dragon.getBlockExplosionResistance(explosion, level, mutPos, state, fluid, r);
                                resistance = (r + 0.3F) * 0.3F;
                            }
                            resistanceMap.put(mutPos.immutable(), resistance);
                        }
                        power -= resistance;
                        if (power <= 0.0F) {
                            break;
                        }
                        if (!affected.contains(mutPos)
                                && dragon.shouldBlockExplode(explosion, level, mutPos, level.getBlockState(mutPos), power)) {
                            affected.add(mutPos.immutable());
                        }
                        x += dx * 0.3D;
                        y += dy * 0.3D;
                        z += dz * 0.3D;
                    }
                }
            }
        }
        return new ArrayList<>(affected);
    }

    private static void hurtEntities(ServerLevel level, EntityDragonBase dragon, Explosion explosion, Vec3 center, float size) {
        float radius = size * 2.0F;
        Entity controller = dragon.getControllingPassenger();
        BlastEntities.affect(level, dragon, explosion, center, size, entity -> entity == controller, (entity, impact) -> {
            entity.hurt(level.damageSources().explosion(explosion),
                    ChargeMath.explosionDamage(impact, IafCompat.get().chargeBlastDamageFactor(), radius, dragon.isAlliedTo(entity)));
            if (!entity.isAlive()) {
                dragon.randomizeAttacks();
            }
        });
    }
}
