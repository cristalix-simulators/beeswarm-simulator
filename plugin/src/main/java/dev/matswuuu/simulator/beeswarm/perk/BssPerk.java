package dev.matswuuu.simulator.beeswarm.perk;

import dev.matswuuu.simulator.player.SimulatorPlayer;
import lombok.experimental.UtilityClass;

/**
 * The seven perk names the monolith sold, and the two multipliers it applied at the call site.
 * Ported from {@code e08774ee:beeswarm-plugin/src/main/java/dev/matswuuu/beeswarm/perk/Perk.java},
 * which was a {@code record Perk(String name)} holding exactly two of these as constants and
 * nothing else — the other five were string literals at their use sites.
 *
 * <h2>Why the names are here and the definitions are in YAML</h2>
 *
 * <p>A platform {@code PerkDefinition} is a name plus three display fields and
 * <b>no stat</b> (see {@code configs/perk.yml}'s header and
 * {@code BssShopTest.perkDefinitionsGrantNoStatAndSoCannotHideAMismatch}), so the catalogue
 * cannot express what a perk <em>does</em>. The monolith's perks were not buffs: each was a
 * boolean tested at a call site that then chose a multiplier in Java. That is the shape here
 * too, which is why the two numbers below are constants and not config values — inflating
 * {@code perk.yml} to carry them would be inventing a field the platform's
 * {@code PerkDefinition} cannot bind.
 *
 * <p>The names are constants because {@link SimulatorPlayer#hasPerk(String)} is a
 * name comparison, so a renamed perk is a dangling string at every call site and a silently
 * inert purchase. {@code BssPerkWiringTest} holds the shipped file to this set.
 *
 * <h2>The two multipliers, and the third that is missing</h2>
 *
 * <p>{@link #DOUBLE_POLLEN} and {@link #HONEY_SPEED} are both {@code 4}, and both are the
 * monolith's own literals: {@code ServerBeeGatherHandler} wrote
 * {@code hasPerk(Perk.DOUBLE_POLLEN) ? 4D : 1D} and {@code PollenConversionService} wrote
 * {@code subscriptions.containsKey("honey_speed") ? 4D : 1D}. Note the contradiction with the
 * display text, which the monolith's own localisation called "2 times" — the code is what
 * paid players, so the code is what is carried, and the divergence is recorded in
 * {@code configs/perk.yml} rather than resolved.
 *
 * <p><b>{@link #SPEED_WALK} has no multiplier here, on purpose.</b> The monolith applied its
 * {@code 1.15} in {@code User.getWalkSpeed()}, a per-tick walk-speed override on its own
 * {@code User} class. This port has no such override and no listener that would want one, so
 * declaring the constant would be a number nothing reads — the same lie the composition root
 * states a rule about, in a smaller package. {@code speed-walk} is declared in
 * {@code perk.yml} because the monolith sold it, and inert because nothing applies it; the
 * mob and movement waves are where that changes.
 */
@UtilityClass
public class BssPerk {

    /**
     * {@code "double_pollen"} — the monolith's {@code Perk.DOUBLE_POLLEN}, its only other
     * constant. Multiplies every bee's trip by {@link #DOUBLE_POLLEN}.
     */
    public static final String DOUBLE_POLLEN = "double_pollen";

    /** {@code "honey_speed"} — a bare literal at its one use site in the monolith. */
    public static final String HONEY_SPEED = "honey_speed";

    /** {@code "auto-quest"} — the monolith's {@code Perk.AUTO_QUEST}. */
    public static final String AUTO_QUEST = "auto-quest";

    /** {@code "fast-mob-respawn-perk"} — a bare literal in the monolith's {@code GamePlayerUtil}. */
    public static final String FAST_MOB_RESPAWN = "fast-mob-respawn-perk";

    /** {@code "speed-walk"} — a bare literal in the monolith's {@code User.getWalkSpeed()}. */
    public static final String SPEED_WALK = "speed-walk";

    /**
     * {@code "amulet-storage"} — granted 50 amulet slots in the monolith's {@code ItemService}.
     * On this platform the effect lands through {@link #CARGO_MODULE} and
     * {@code simulator.player.cargoModuleLimits}; see {@code configs/perk.yml}.
     */
    public static final String AMULET_STORAGE = "amulet-storage";

    /**
     * {@code "modifier-storage"} — granted 300 modifier slots in the monolith's {@code ItemService}.
     * Same collapse as {@link #AMULET_STORAGE}.
     */
    public static final String MODIFIER_STORAGE = "modifier-storage";

    /**
     * {@code "cargo-module"} — <b>the platform's</b> name, not the monolith's, and the one perk
     * here the platform reads on its own. {@code SimulatorPlayerService.initializeInventory}
     * tests {@code hasPerk(CargoModuleDonateProcessor.ID)}, whose {@code ID} is this literal,
     * and merges {@code PlayerConfig.cargoModuleLimits} into the inventory limits when it is
     * true. Not re-declared from the platform's constant on purpose: the string has to be
     * equal, and a test that compared the two would be asserting the platform against itself.
     */
    public static final String CARGO_MODULE = "cargo-module";

    /**
     * {@code "vip-perk"} — likewise the platform's, and likewise required by name rather than
     * by type: {@code PerkService}'s VIP provider does {@code gameObjectService.create} with
     * this literal, and {@code GameObjectService} keys its definitions by
     * {@code GameObjectDefinition#getName()}.
     */
    public static final String VIP_PERK = "vip-perk";

    /**
     * The monolith's {@code 4D} for {@link #DOUBLE_POLLEN}, applied by
     * {@code dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler}.
     */
    public static final double DOUBLE_POLLEN_MULTIPLIER = 4D;

    /**
     * The monolith's {@code 4D} for {@link #HONEY_SPEED}, applied by
     * {@code dev.matswuuu.simulator.beeswarm.hive.PollenConversionService}.
     */
    public static final double HONEY_SPEED_MULTIPLIER = 4D;

    /**
     * What {@code DOUBLE_POLLEN} is worth to this player: the monolith's
     * {@code hasPerk(Perk.DOUBLE_POLLEN) ? 4D : 1D}, verbatim.
     *
     * <p>A method rather than another constant for the same reason the monolith wrote the
     * expression inline: the no-perk branch is {@code 1}, and a {@code 1} multiplier is
     * exact rather than approximate, so keeping the multiplication in the chain costs
     * nothing and keeps the perk visible in the arithmetic instead of absent from it.
     *
     * @param player the trip's owner; a {@code null} is not possible here and would throw,
     *               which is the loud answer to a handler that resolved a player it then
     *               handed to the pricing
     */
    public static double doublePollenMultiplier(SimulatorPlayer player) {
        return player.hasPerk(DOUBLE_POLLEN) ? DOUBLE_POLLEN_MULTIPLIER : 1D;
    }

    /**
     * What {@link #HONEY_SPEED} is worth to this player: the monolith's
     * {@code subscriptions.containsKey("honey_speed") ? 4D : 1D}, verbatim.
     */
    public static double honeySpeedMultiplier(SimulatorPlayer player) {
        return player.hasPerk(HONEY_SPEED) ? HONEY_SPEED_MULTIPLIER : 1D;
    }

}
