package lumenraku.classicdragonbreath.compat;

import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;

import java.nio.file.Files;
import java.util.function.Predicate;

/**
 * Which Ice and Fire is installed. Detected by class files, since old RLCraft port builds share the official version number.
 * Also used while mixins load, so it only looks for files and touches no Minecraft or Ice and Fire classes.
 */
public enum IafVariant {
    /** Ice and Fire: RLCraft Modern 2.8.10 or newer. */
    RLCRAFT,
    /** Ice and Fire: Dragons 2.1.13 (1.20.1). */
    OFFICIAL,
    UNSUPPORTED;

    private static final String PACKAGE = "com.github.alexthe666.iceandfire.";

    static IafVariant detect(Predicate<String> hasClass) {
        if (hasClass.test(PACKAGE + "block.DragonForgeType")) {
            return RLCRAFT;
        }
        return hasClass.test(PACKAGE + "entity.IafDragonAttacks") ? OFFICIAL : UNSUPPORTED;
    }

    public static IafVariant current() {
        return Holder.CURRENT;
    }

    /** Whether the installed Ice and Fire jar contains this class. */
    public static boolean hasIafClass(String className) {
        ModFileInfo mod = LoadingModList.get().getModFileById("iceandfire");
        return mod != null && Files.exists(mod.getFile().findResource((className.replace('.', '/') + ".class").split("/")));
    }

    private static final class Holder {
        private static final IafVariant CURRENT = detect(IafVariant::hasIafClass);
    }
}
