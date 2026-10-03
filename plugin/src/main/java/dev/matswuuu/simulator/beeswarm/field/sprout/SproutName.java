package dev.matswuuu.simulator.beeswarm.field.sprout;

/**
 * The seven sprout names, as the string constants they are in {@code configs/sprout.yml}.
 * The monolith's {@code dev.matswuuu.beeswarm.field.sprout.SproutName}, verbatim — including its
 * shape.
 *
 * <h2>Constants and not an enum, and the reason is that the names come from config</h2>
 *
 * <p>A name reaches {@link SproutService} as a {@code String} in four places: as a key of
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig#getSproutChances()}, as a
 * key of {@link dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig#getTypes()}, as an
 * argument to the admin spawn path, and as what the sweep reads off a live
 * {@link Sprout}. Turning those into an enum member would need a name→member step at every entry
 * point and a member→name step at every exit, and it would make a {@code /sim reload} that adds an
 * eighth kind a bind failure rather than a working kind nobody has written a constant for.
 *
 * <p>It also buys nothing: the monolith's own {@code @UtilityClass} was seven {@code String}s, and
 * {@code FieldService} reaches its colours through {@code PollenColor} rather than a per-field
 * constant class. This is the same call {@code dev.matswuuu.simulator.beeswarm.field.FieldColor}
 * made for the field colours.
 *
 * <h2>{@link #MOON_SPROUT} has a table and no weight, on purpose</h2>
 *
 * <p>It is absent from {@code sproutChances} — see
 * {@link dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig} — because
 * {@link SproutService} substitutes it for a drawn common sprout when the world clock says night.
 * That is the monolith's {@code getRandomSproutName}, whole.
 *
 * <h2>The names are lower-case and unseparated</h2>
 *
 * <p>{@code commonsprout}, not {@code common-sprout}: they are a config key, an admin command
 * argument and a localization key stem in the monolith, and all three were the unseparated string.
 * Nothing here reformats them.
 */
public final class SproutName {

    /** {@code commonsprout} — the kind 62% of the weighted draw produces. Weight {@code 60}. */
    public static final String COMMON_SPROUT = "commonsprout";

    /** {@code raresprout} — {@code raresprout}'s parent is {@link #COMMON_SPROUT}. Weight {@code 28}. */
    public static final String RARE_SPROUT = "raresprout";

    /** {@code epicsprout} — {@code epicsprout}'s parent is {@link #RARE_SPROUT}. Weight {@code 3}. */
    public static final String EPIC_SPROUT = "epicsprout";

    /**
     * {@code legendarysprout} — {@code legendarysprout}'s parent is {@link #EPIC_SPROUT}. Weight
     * {@code 0.15}, which is 0.16% of the draw.
     */
    public static final String LEGENDARY_SPROUT = "legendarysprout";

    /**
     * {@code emeraldsprout} — {@code emeraldsprout}'s parent is {@link #LEGENDARY_SPROUT}. Weight
     * {@code 0.02}, which is 0.02% of the draw: roughly one in 4800.
     */
    public static final String EMERALD_SPROUT = "emeraldsprout";

    /**
     * {@code gummysprout} — a root, not part of the chain, and its table is gumdrops rather than
     * treats. Weight {@code 5}.
     */
    public static final String GUMMY_SPROUT = "gummysprout";

    /**
     * {@code moonsprout} — a root, and the night substitute for {@link #COMMON_SPROUT}. It is
     * <b>not</b> in {@code sproutChances}: see {@link SproutService#spawnSprout} for the rule and
     * {@link dev.matswuuu.simulator.beeswarm.field.sprout.config.SproutConfig} for why.
     */
    public static final String MOON_SPROUT = "moonsprout";

    private SproutName() {
    }

}
