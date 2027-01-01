package lumenraku.classicdragonbreath.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Mod config (config/classicdragonbreath-common.toml). Defaults are the 1.12.2 RLCraft (Ice and Fire 2.2.9) values. */
public final class BreathConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.DoubleValue FIRE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ICE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue EXPLOSION_POWER_PER_STAGE;
    public static final ForgeConfigSpec.IntValue FIRE_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue PROJECTILE_LIFETIME_TICKS;
    public static final ForgeConfigSpec.EnumValue<BreathRenderStyle> RENDER_STYLE;
    public static final ForgeConfigSpec.BooleanValue BLAST_HURTS_ENTITIES;
    public static final ForgeConfigSpec.BooleanValue CLASSIC_BLOCK_RULES;
    public static final ForgeConfigSpec.BooleanValue LIGHTNING_SHOCK;
    public static final ForgeConfigSpec.IntValue LIGHTNING_SHOCK_TICKS;
    public static final ForgeConfigSpec.BooleanValue CHARGE_ENABLED;
    public static final ForgeConfigSpec.BooleanValue CLASSIC_WEAPON_LIGHTNING;

    public static final ForgeConfigSpec.DoubleValue OFFICIAL_ICE_BLAST_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue OFFICIAL_LIGHTNING_BLAST_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue OFFICIAL_CHARGE_BLAST_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue OFFICIAL_LIGHTNING_KNOCKBACK;
    public static final ForgeConfigSpec.BooleanValue OFFICIAL_BLOCKS_REVERT;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Every option starts with the Ice and Fire version it works with:",
                "[Both]                 Ice and Fire: RLCraft Modern and the official Ice and Fire: Dragons",
                "[RLCraft Modern only]  no effect with the official Ice and Fire: Dragons",
                "[Official only]        no effect with Ice and Fire: RLCraft Modern")
                .push("breath");
        ENABLED = b.comment("[Both] true: fire, ice and lightning dragons shoot 1.12.2-style breath projectiles.",
                        "false: use Ice and Fire's own beam breath.")
                .define("enabled", true);
        FIRE_DAMAGE = b.comment("[Both] Damage of a direct hit from a fire breath projectile (same for every dragon stage).")
                .defineInRange("fireBreathDamage", 3.0D, 0.0D, 1000.0D);
        ICE_DAMAGE = b.comment("[Both] Damage of a direct hit from an ice breath projectile (same for every dragon stage).")
                .defineInRange("iceBreathDamage", 3.0D, 0.0D, 1000.0D);
        EXPLOSION_POWER_PER_STAGE = b.comment("[Both] Blast power where a projectile hits = dragon stage x this value. Higher values char or freeze a wider area.")
                .defineInRange("explosionPowerPerStage", 2.5D, 0.0D, 20.0D);
        FIRE_INTERVAL_TICKS = b.comment("[Both] Ticks between projectiles while breathing (20 ticks = 1 second).")
                .defineInRange("fireIntervalTicks", 3, 1, 40);
        PROJECTILE_LIFETIME_TICKS = b.comment("[Both] Ticks before a projectile that hits nothing disappears.")
                .defineInRange("projectileLifetimeTicks", 160, 20, 1200);
        RENDER_STYLE = b.comment("[Both] Particles of fire and ice breath in flight. Lightning always uses the 1.12.2 look.",
                        "CLASSIC: 1.12.2 look. Shrinking vanilla flames, rising snowflakes and a smoke trail.",
                        "MODERN: Ice and Fire 1.20 dragon flame and frost particles, scaled with the projectile. Ice leaves a snowflake trail.",
                        "CLASSIC and MODERN are only particle looks. MODERN does not mean Ice and Fire: RLCraft Modern.",
                        "Visual only. Damage, speed and block changes stay the same.")
                .defineEnum("renderStyle", BreathRenderStyle.CLASSIC);
        BLAST_HURTS_ENTITIES = b.comment("[Both] true: ice and lightning breath blasts also hurt nearby entities, as in 1.12.2 (radius = blast power x 2).",
                        "Ice freezes and lightning knocks back. Where to change the damage:",
                        "  RLCraft Modern: Ice/Lightning Dragon Explosion Damage in iceandfire-common.toml",
                        "  Official: the [official] section below",
                        "Fire breath blasts never hurt entities in 1.12.2, so this does not affect them.",
                        "false: blasts only change blocks, and only direct hits deal damage.")
                .define("blastHurtsEntities", true);
        CLASSIC_BLOCK_RULES = b.comment("[Both] true: breath blasts change blocks by the 1.12.2 rules (all stone and wood blocks are affected, leaves are destroyed,",
                        "fire and lightning remove water, lightning also turns sand into fulgurite, with RLCraft Modern only).",
                        "false: Ice and Fire 1.20 rules (only basic stones, logs and planks change; flowers, crops and snow layers are removed).")
                .define("classicBlockRules", true);
        LIGHTNING_SHOCK = b.comment("[Both] true: lightning breath blasts apply the Shocked effect (slower movement) when the Apothecary mod is installed.",
                        "Without Apothecary this does nothing. Needs blastHurtsEntities = true.",
                        "How much it slows is set by Shocked_Speed_Decrease in apothecary-common.toml.",
                        "This replaces the Lycanites Mobs paralysis, so the Lightning Dragon Paralysis options of RLCraft Modern do not affect classic breath.")
                .define("lightningShock", true);
        LIGHTNING_SHOCK_TICKS = b.comment("[Both] Duration of the Shocked effect in ticks (20 ticks = 1 second). Every new hit restarts it.")
                .defineInRange("lightningShockTicks", 10, 1, 1200);
        b.pop();
        b.push("charge");
        CHARGE_ENABLED = b.comment("[Both] true: dragon charge attacks work as in 1.12.2 (speed, a breath blast and a block-breaking charge explosion).",
                        "false: use Ice and Fire's own charge attacks.")
                .define("enabled", true);
        b.pop();
        b.push("lightning");
        CLASSIC_WEAPON_LIGHTNING = b.comment("[RLCraft Modern only] true: chain lightning from lightning dragon weapons, arrows and armor uses the 1.12.2 look and sound.",
                        "false: use Ice and Fire's own chain lightning look and sound. Damage is the same either way.",
                        "The official Ice and Fire: Dragons has no chain lightning.")
                .define("classicWeaponLightning", true);
        b.pop();
        b.comment("Only used with the official Ice and Fire: Dragons.",
                "With Ice and Fire: RLCraft Modern, change the matching options in iceandfire-common.toml instead.")
                .push("official");
        OFFICIAL_ICE_BLAST_DAMAGE = b.comment("[Official only] Damage multiplier of ice breath blasts (1.12.2 default: 7).",
                        "RLCraft Modern: Ice Dragon Explosion Damage in iceandfire-common.toml")
                .defineInRange("iceExplosionDamage", 7.0D, 0.0D, 1000.0D);
        OFFICIAL_LIGHTNING_BLAST_DAMAGE = b.comment("[Official only] Damage multiplier of lightning breath blasts (1.12.2 default: 7).",
                        "RLCraft Modern: Lightning Dragon Explosion Damage in iceandfire-common.toml")
                .defineInRange("lightningExplosionDamage", 7.0D, 0.0D, 1000.0D);
        OFFICIAL_CHARGE_BLAST_DAMAGE = b.comment("[Official only] Damage multiplier of charge explosions (1.12.2 default: 7).",
                        "RLCraft Modern: Dragon Charge Explosion Damage in iceandfire-common.toml")
                .defineInRange("chargeExplosionDamage", 7.0D, 0.0D, 1000.0D);
        OFFICIAL_LIGHTNING_KNOCKBACK = b.comment("[Official only] Whether lightning breath blasts knock entities back.",
                        "RLCraft Modern: Lightning Dragon Knockback in iceandfire-common.toml")
                .define("lightningKnockback", true);
        OFFICIAL_BLOCKS_REVERT = b.comment("[Official only] Whether charred, frozen and crackled blocks turn back over time (when classicBlockRules is true).",
                        "RLCraft Modern: Dragon Affected Blocks Revert in iceandfire-common.toml")
                .define("affectedBlocksRevert", true);
        b.pop();
        SPEC = b.build();
    }

    /** Particle style of fire and ice breath. */
    public enum BreathRenderStyle {
        CLASSIC,
        MODERN
    }

    private BreathConfig() {
    }
}
