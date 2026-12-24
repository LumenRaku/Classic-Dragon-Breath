package lumenraku.classicdragonbreath.compat;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IafVariantTest {
    private static final String FORGE_TYPE = "com.github.alexthe666.iceandfire.block.DragonForgeType";
    private static final String ATTACKS = "com.github.alexthe666.iceandfire.entity.IafDragonAttacks";

    @Test
    void rlcraftModernIsRecognised() {
        assertEquals(IafVariant.RLCRAFT, IafVariant.detect(Set.of(FORGE_TYPE)::contains));
    }

    @Test
    void officialIsRecognised() {
        assertEquals(IafVariant.OFFICIAL, IafVariant.detect(Set.of(ATTACKS)::contains));
    }

    /** Neither edition, like old RLCraft port builds that share the official version number. */
    @Test
    void anythingElseIsUnsupported() {
        assertEquals(IafVariant.UNSUPPORTED, IafVariant.detect(name -> false));
    }
}
