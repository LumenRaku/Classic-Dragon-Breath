package lumenraku.classicdragonbreath.breath;

import com.github.alexthe666.iceandfire.block.BlockCharedPath;
import com.github.alexthe666.iceandfire.block.BlockFallingReturningState;
import com.github.alexthe666.iceandfire.block.BlockReturningState;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import lumenraku.classicdragonbreath.compat.IafCompat;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

/**
 * Block changes of the 1.12.2 (Ice and Fire 2.2.9) Fire/Ice/LightningExplosion.doExplosionB.
 * 1.20 has no block materials, so they are matched like this:
 * rock = bass drum sound and needs the correct tool, wood = bass sound and ignited by lava.
 */
public final class ClassicBlockRules {
    private ClassicBlockRules() {
    }

    public static BlockState transform(BreathElement element, BlockState in) {
        Block block = in.getBlock();
        boolean revert = IafCompat.get().blocksRevert();
        if (block == Blocks.DIRT_PATH) {
            return pick(element, IafBlockRegistry.CHARRED_DIRT_PATH.get(), IafBlockRegistry.FROZEN_DIRT_PATH.get(),
                    IafBlockRegistry.CRACKLED_DIRT_PATH.get()).defaultBlockState().setValue(BlockCharedPath.REVERTS, revert);
        }
        if (block == Blocks.GRASS_BLOCK) {
            return pick(element, IafBlockRegistry.CHARRED_GRASS.get(), IafBlockRegistry.FROZEN_GRASS.get(),
                    IafBlockRegistry.CRACKLED_GRASS.get()).defaultBlockState().setValue(BlockReturningState.REVERTS, revert);
        }
        if (block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL || block == Blocks.ROOTED_DIRT) {
            return pick(element, IafBlockRegistry.CHARRED_DIRT.get(), IafBlockRegistry.FROZEN_DIRT.get(),
                    IafBlockRegistry.CRACKLED_DIRT.get()).defaultBlockState().setValue(BlockReturningState.REVERTS, revert);
        }
        boolean water = in.is(Blocks.WATER);
        if (in.is(BlockTags.LEAVES) || water && element != BreathElement.ICE) {
            return Blocks.AIR.defaultBlockState();
        }
        if (block == Blocks.GRAVEL) {
            return pick(element, IafBlockRegistry.CHARRED_GRAVEL.get(), IafBlockRegistry.FROZEN_GRAVEL.get(),
                    IafBlockRegistry.CRACKLED_GRAVEL.get()).defaultBlockState().setValue(BlockFallingReturningState.REVERTS, revert);
        }
        if (water) {
            return Blocks.ICE.defaultBlockState();
        }
        if (isWood(in)) {
            return (element == BreathElement.ICE ? IafBlockRegistry.FROZEN_SPLINTERS.get() : IafBlockRegistry.ASH.get()).defaultBlockState();
        }
        if (isRock(in)) {
            Block ownCobble = pick(element, IafBlockRegistry.CHARRED_COBBLESTONE.get(), IafBlockRegistry.FROZEN_COBBLESTONE.get(),
                    IafBlockRegistry.CRACKLED_COBBLESTONE.get());
            boolean cobble = block == ownCobble || block == Blocks.COBBLESTONE || block == Blocks.MOSSY_COBBLESTONE
                    || block == Blocks.COBBLESTONE_WALL;
            Block result = cobble ? ownCobble : pick(element, IafBlockRegistry.CHARRED_STONE.get(), IafBlockRegistry.FROZEN_STONE.get(),
                    IafBlockRegistry.CRACKLED_STONE.get());
            return result.defaultBlockState().setValue(BlockReturningState.REVERTS, revert);
        }
        if (element == BreathElement.LIGHTNING && (in.is(BlockTags.SAND) || block == Blocks.SOUL_SAND)) {
            return IafCompat.get().lightningSand(in);
        }
        return in;
    }

    private static Block pick(BreathElement element, Block fire, Block ice, Block lightning) {
        return switch (element) {
            case FIRE -> fire;
            case ICE -> ice;
            case LIGHTNING -> lightning;
        };
    }

    static boolean isWood(BlockState state) {
        return state.instrument() == NoteBlockInstrument.BASS && state.ignitedByLava();
    }

    static boolean isRock(BlockState state) {
        return state.instrument() == NoteBlockInstrument.BASEDRUM && state.requiresCorrectToolForDrops();
    }
}
