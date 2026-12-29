package lumenraku.classicdragonbreath.test;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import lumenraku.classicdragonbreath.ClassicDragonBreath;
import lumenraku.classicdragonbreath.breath.ClassicDragonExplosion;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.Map;

/** Checks that the optimized blast picks the same blocks as a direct port of the 1.12.2 ray loop. */
@GameTestHolder(ClassicDragonBreath.MODID)
@PrefixGameTestTemplate(false)
public class BlastShapeGameTests {
    private static final Block[] TERRAIN = {Blocks.STONE, Blocks.DIRT, Blocks.OAK_PLANKS, Blocks.OAK_LEAVES, Blocks.OBSIDIAN,
            Blocks.BEDROCK, Blocks.GLASS, Blocks.WATER, Blocks.SAND};

    @GameTest(template = "platform", batch = "cdb_blast_shape")
    public static void blastShapeMatchesOriginal(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        EntityDragonBase dragon = BreathGameTests.stageFourDragon(h, IafEntityRegistry.FIRE_DRAGON.get(), new BlockPos(1, 7, 1));
        RandomSource layout = RandomSource.create(7L);
        for (BlockPos pos : BlockPos.betweenClosed(2, 2, 2, 13, 6, 13)) {
            if (layout.nextInt(3) == 0) {
                level.setBlock(h.absolutePos(pos), TERRAIN[layout.nextInt(TERRAIN.length)].defaultBlockState(), 2 | 16);
            }
        }
        Vec3 center = h.absoluteVec(new Vec3(8.3D, 4.2D, 7.9D));
        for (float power : new float[]{0.5F, 2.5F, 7.5F, 12.5F}) {
            for (int seed = 0; seed < 8; seed++) {
                level.getRandom().setSeed(seed);
                LongOpenHashSet solid = new LongOpenHashSet();
                LongOpenHashSet affected = new LongOpenHashSet();
                original(level, dragon, center, power, solid, affected);
                level.getRandom().setSeed(seed);
                ClassicDragonExplosion.Blast blast = ClassicDragonExplosion.collectBlocks(level, dragon, center, power);
                h.assertTrue(affected.equals(blast.affected()), "Changed blocks differ: power " + power + ", original " + affected.size() + ", now " + blast.affected().size());
                h.assertTrue(solid.equals(blast.solid()), "Reached blocks differ: power " + power + ", original " + solid.size() + ", now " + blast.solid().size());
            }
        }
        h.succeed();
    }

    /** Direct port of the 1.12.2 doExplosionA ray loop. */
    private static void original(ServerLevel level, Entity exploder, Vec3 center, float power, LongOpenHashSet solid, LongOpenHashSet affected) {
        RandomSource random = level.getRandom();
        Map<BlockPos, Float> resistances = new HashMap<>();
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
                    float f = power * (0.7F + random.nextFloat() * 0.6F);
                    double x = center.x;
                    double y = center.y;
                    double z = center.z;
                    for (; f > 0.0F; f -= 0.22500001F) {
                        BlockPos pos = BlockPos.containing(x, y, z);
                        if (!level.isInWorldBounds(pos)) {
                            break;
                        }
                        BlockState state = level.getBlockState(pos);
                        if (!state.isAir()) {
                            solid.add(pos.asLong());
                        }
                        f -= resistances.computeIfAbsent(pos, p -> state.isAir() ? 0.0F
                                : (Math.max(state.getExplosionResistance(level, p, null),
                                state.getFluidState().getExplosionResistance(level, p, null)) + 0.3F) * 0.3F);
                        if (f <= 0.0F) {
                            break;
                        }
                        if (state.canEntityDestroy(level, pos, exploder)) {
                            affected.add(pos.asLong());
                        }
                        x += d0 / d3 * 0.30000001192092896D;
                        y += d1 / d3 * 0.30000001192092896D;
                        z += d2 / d3 * 0.30000001192092896D;
                    }
                }
            }
        }
    }
}
