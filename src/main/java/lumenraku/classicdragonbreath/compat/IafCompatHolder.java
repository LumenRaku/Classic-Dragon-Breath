package lumenraku.classicdragonbreath.compat;

/** Loads only the implementation for the installed version, because the other one refers to missing classes. */
final class IafCompatHolder {
    static final IafCompat INSTANCE = create();

    private IafCompatHolder() {
    }

    private static IafCompat create() {
        return switch (IafVariant.current()) {
            case RLCRAFT -> new RlcraftCompat();
            case OFFICIAL -> new OfficialCompat();
            case UNSUPPORTED -> throw new IllegalStateException("Classic Dragon Breath needs Ice and Fire: RLCraft Modern 2.8.10+ "
                    + "or Ice and Fire: Dragons 2.1.13-1.20.1-beta-5");
        };
    }
}
