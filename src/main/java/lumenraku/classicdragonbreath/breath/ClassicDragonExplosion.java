package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.api.event.DragonFireDamageWorldEvent;
import com.github.alexthe666.iceandfire.block.IDragonProof;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonCharge;
import com.github.alexthe666.iceandfire.entity.props.EntityDataProvider;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import lumenraku.classicdragonbreath.compat.ApothecaryShock;
import lumenraku.classicdragonbreath.compat.IafCompat;
import lumenraku.classicdragonbreath.config.BreathConfig;
import lumenraku.classicdragonbreath.entity.DragonBreathProjectile;
import lumenraku.classicdragonbreath.network.BreathNetwork;
import lumenraku.classicdragonbreath.network.ExplosionParticlesPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Port of the FireExplosion / IceExplosion / LightningExplosion from 1.12.2 RLCraft (Ice and Fire 2.2.9).
 * Turns blocks into charred, frozen or crackled ones instead of breaking them.
 */
public final class ClassicDragonExplosion {
    private static final float UNKNOWN = -1.0F;

    private ClassicDragonExplosion() {
    }

    /** solid: non-air blocks the rays reached. affected: positions they still had power to change, air included. Both hold BlockPos.asLong values. */
    public record Blast(LongOpenHashSet solid, LongOpenHashSet affected) {
    }

    public static void explode(ServerLevel level, EntityDragonBase dragon, BreathElement element, Vec3 center, float power) {
        // In 2.2.9 only ice and lightning blasts hurt nearby entities. This runs before the blocks change, as in the original.
        if (element != BreathElement.FIRE && BreathConfig.BLAST_HURTS_ENTITIES.get()) {
            hurtEntities(level, dragon, element, center, power);
        }
        if (MinecraftForge.EVENT_BUS.post(new DragonFireDamageWorldEvent(dragon, center.x, center.y, center.z))) {
            return;
        }
        Blast blast = collectBlocks(level, dragon, center, power);

        // Dragon forges heat up regardless of griefing, as in 1.12.2.
        for (LongIterator it = blast.solid().iterator(); it.hasNext(); ) {
            if (level.getBlockEntity(BlockPos.of(it.nextLong())) instanceof TileEntityDragonforgeInput forge) {
                IafCompat.get().heatForge(forge, element);
            }
        }

        boolean canChange = ForgeEventFactory.getMobGriefingEvent(level, dragon) && DragonUtils.canGrief(dragon);
        RandomSource random = level.getRandom();
        FloatArrayList particles = new FloatArrayList();
        for (LongIterator it = blast.affected().iterator(); it.hasNext(); ) {
            BlockPos pos = BlockPos.of(it.nextLong());
            if (random.nextFloat() > 0.95F) {
                // 1.12: starts at a random spot in the block and flies outward.
                double x = pos.getX() + random.nextFloat();
                double y = pos.getY() + random.nextFloat();
                double z = pos.getZ() + random.nextFloat();
                double[] v = BreathMath.explosionParticleVelocity(x - center.x, y - center.y, z - center.z, power,
                        random.nextFloat(), random.nextFloat());
                addParticle(particles, x, y, z, v);
            }
            if (!canChange) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof IDragonProof || !DragonUtils.canDragonBreak(state, dragon)) {
                continue;
            }
            // The Ice and Fire rules turn snow layers into frozen dirt, a full block. New snow would land on top
            // and pile up with every shot, so ice breath leaves snow layers as they are.
            if (element == BreathElement.ICE && state.is(Blocks.SNOW)) {
                continue;
            }
            BlockState transformed = element.transform(state);
            if (transformed != state) {
                level.setBlockAndUpdate(pos, transformed);
            }
        }

        if (!particles.isEmpty()) {
            BreathNetwork.sendExplosionParticles(level, center, new ExplosionParticlesPacket(element, false, particles.toFloatArray()));
        }

        if (canChange && element != BreathElement.LIGHTNING) {
            for (LongIterator it = blast.affected().iterator(); it.hasNext(); ) {
                BlockPos pos = BlockPos.of(it.nextLong());
                if (random.nextInt(3) == 0 && level.getBlockState(pos).isAir()
                        && level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())) {
                    if (element == BreathElement.FIRE) {
                        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
                    } else {
                        level.setBlockAndUpdate(pos, Blocks.SNOW.defaultBlockState()
                                .setValue(SnowLayerBlock.LAYERS, random.nextInt(7) + 1));
                    }
                }
            }
        }
    }

    /**
     * Rays of the 1.12.2 doExplosionA, using the surface of a 16x16x16 grid.
     * The vertical part is k / 3 as in the original, so rays spread sideways and upward more than down.
     */
    public static Blast collectBlocks(Level level, Entity exploder, Vec3 center, float power) {
        RandomSource random = level.getRandom();
        LongOpenHashSet solid = new LongOpenHashSet();
        LongOpenHashSet affected = new LongOpenHashSet();
        Long2FloatOpenHashMap resistances = new Long2FloatOpenHashMap();
        resistances.defaultReturnValue(UNKNOWN);
        BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();

        for (int j = 0; j < 16; ++j) {
            for (int k = 0; k < 16; ++k) {
                for (int l = 0; l < 16; ++l) {
                    if (j != 0 && j != 15 && k != 0 && k != 15 && l != 0 && l != 15) {
                        continue;
                    }
                    double d0 = (float) j / 15.0F * 2.0F - 1.0F;
                    double d1 = (float) k / 3.0F * 2.0F - 1.0F;
                    double d2 = (float) l / 15.0F * 2.0F - 1.0F;
                    double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                    d0 /= d3;
                    d1 /= d3;
                    d2 /= d3;
                    float f = power * (0.7F + random.nextFloat() * 0.6F);
                    double x = center.x;
                    double y = center.y;
                    double z = center.z;

                    // A step is only 0.3 blocks, so a ray stays in the same block for several steps. Look it up once per block.
                    long last = Long.MIN_VALUE;
                    float resistance = 0.0F;
                    boolean checked = false;

                    for (; f > 0.0F; f -= 0.22500001F) {
                        mutPos.set(x, y, z);
                        long key = mutPos.asLong();
                        if (key != last) {
                            if (!level.isInWorldBounds(mutPos)) {
                                break;
                            }
                            last = key;
                            checked = false;
                            resistance = resistances.get(key);
                            if (resistance == UNKNOWN) {
                                BlockState state = level.getBlockState(mutPos);
                                if (state.isAir()) {
                                    resistance = 0.0F;
                                } else {
                                    solid.add(key);
                                    float r = Math.max(state.getExplosionResistance(level, mutPos, null),
                                            state.getFluidState().getExplosionResistance(level, mutPos, null));
                                    resistance = (r + 0.3F) * 0.3F;
                                }
                                resistances.put(key, resistance);
                            }
                        }
                        f -= resistance;
                        if (f <= 0.0F) {
                            break;
                        }
                        if (!checked) {
                            checked = true;
                            if (!affected.contains(key) && level.getBlockState(mutPos).canEntityDestroy(level, mutPos, exploder)) {
                                affected.add(key);
                            }
                        }
                        x += d0 * 0.30000001192092896D;
                        y += d1 * 0.30000001192092896D;
                        z += d2 * 0.30000001192092896D;
                    }
                }
            }
        }
        return new Blast(solid, affected);
    }

    /**
     * Entity part of the 1.12.2 Ice/LightningExplosion. Skips allies and the dragon's passengers.
     * Deals 1/6 damage to the owner and their pets and 1/3 to others. Ice freezes for 10 seconds, lightning knocks back.
     * Applies the Apothecary Shocked effect instead of the 1.12.2 Lycanites paralysis, if that mod is installed.
     */
    private static void hurtEntities(ServerLevel level, EntityDragonBase dragon, BreathElement element, Vec3 center, float power) {
        float radius = power * 2.0F;
        Explosion explosion = new Explosion(level, dragon, null, null, center.x, center.y, center.z, power, false,
                Explosion.BlockInteraction.KEEP);
        BlastEntities.affect(level, dragon, explosion, center, power,
                entity -> dragon.hasPassenger(entity) || entity instanceof DragonBreathProjectile
                        || entity instanceof EntityDragonCharge || entity.isAlliedTo(dragon),
                (entity, impact) -> {
                    boolean ownerSide = entity instanceof LivingEntity living && dragon.isOwnedBy(living)
                            || entity instanceof TamableAnimal tamable && DragonUtils.hasSameOwner(tamable, dragon);
                    float damage = BreathMath.blastDamage(impact, IafCompat.get().blastDamageFactor(element), radius, ownerSide);
                    boolean hurt = entity.hurt(element.blastDamageSource(dragon), damage);
                    if (hurt && !ownerSide && entity instanceof LivingEntity living
                            && !IafCompat.get().resistsEffect(living, element)) {
                        applyEffect(element, living, dragon);
                    }
                    if (!entity.isAlive()) {
                        IafCompat.get().chooseNextAttack(dragon);
                    }
                });
    }

    private static void applyEffect(BreathElement element, LivingEntity living, EntityDragonBase dragon) {
        if (element == BreathElement.ICE) {
            EntityDataProvider.getCapability(living).ifPresent(data -> data.frozenData.setFrozen(living, 200));
        } else if (element == BreathElement.LIGHTNING) {
            IafCompat.get().knockBack(living, dragon);
            ApothecaryShock.apply(living, dragon);
        }
    }

    static void addParticle(FloatArrayList out, double x, double y, double z, double[] velocity) {
        out.add((float) x);
        out.add((float) y);
        out.add((float) z);
        out.add((float) velocity[0]);
        out.add((float) velocity[1]);
        out.add((float) velocity[2]);
    }
}
