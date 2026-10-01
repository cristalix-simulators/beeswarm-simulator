package dev.matswuuu.simulator.beeswarm.bee;

import java.util.List;

/**
 * A bee type's colour — the monolith's nested {@code dev.matswuuu.beeswarm.bee.data.Bee.Color},
 * all three constants and in its order, <b>with the treat names the monolith's enum carried</b>.
 *
 * <p><b>It is not {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor}, and it cannot be.</b>
 * That enum is the eight pollen stats the platform composes names from, and it has no
 * {@code COLORLESS}: a bee's colour picks which <em>treats</em> it likes, while a pollen colour picks
 * which stat names exist. Sharing one enum would have put a fourth meaning on a frozen type and made
 * {@code COLORLESS} look like a pollen colour with no stat.
 *
 * <h2>{@link #favoriteTreats()} is the monolith's {@code Bee.Color.favoriteTreats}, verbatim</h2>
 *
 * <p>Three constants carried one {@code List<String> favoriteTreats} each, built from
 * {@code ItemName.SUNFLOWER_SEED, ItemName.PINEAPPLE}, {@code ItemName.BLUEBERRY} and
 * {@code ItemName.STRAWBERRY}. {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService}
 * reads them to decide whether a treat earns the favourite multiplier, and the multiply is
 * {@code BssBeeColor.CHARMLESS} by definition: a colourless bee's favourite treat is the same as
 * every other treat's.
 *
 * <p><b>They are constants here for the same reason they were constants there, and NOT because the
 * config was missing.</b> The monolith's {@code bee.yml} also declared a {@code favourite-food} block
 * holding the same three names, and nothing in the monolith read it —
 * {@code BeeService.getFeedXp} asks {@code beeType.getColor().getFavoriteTreats()}, the enum. A grep
 * for {@code favourite} in the monolith at {@code e08774ee} returns exactly three hits: the config
 * key, the {@code BeeConfiguration} field that would have read it and does not, and the
 * {@code getFavouriteTreatMultiplier} call. So this is the authoritative copy and the config block was
 * a second copy of the same three strings that nothing consulted.
 *
 * <p>Carrying them as constants also removes the failure a config copy would have had: a treat renamed
 * in {@code configs/treat.yml} would silently stop being anybody's favourite, with no error, and a
 * bee colour would quietly stop mattering. {@code BssTreatWiringTest} closes that the other way round
 * — it asserts every name here is a treat {@code treat.yml} actually declares, so the constant is
 * pinned to the catalogue from the Java side and the catalogue is the only thing a rename touches.
 *
 * <h2>What is still absent</h2>
 *
 * <p>The monolith's constant also carried a localized name, which is an i18n string and this project
 * has no i18n layer. So this enum is bound from {@code bee.yml}, it is what
 * {@link BssBeeType#getColor()} returns, and exactly one thing branches on it: the favourite check.
 */
public enum BssBeeColor {

    /**
     * No colour. Twenty-one of the thirty-seven shipped bee types.
     *
     * <p>Its two favourites are the two treats every colourless bee type prefers — the monolith's
     * {@code COLORLESS(ItemName.SUNFLOWER_SEED, ItemName.PINEAPPLE)} — and both are declared in
     * {@code configs/treat.yml} at {@code bond: 25}.
     */
    COLORLESS("sunflower-seed", "pineapple"),

    /**
     * Eight: {@code bumble, cool, bubble, bucko, frosty, diamond, ninja, vicious}.
     *
     * <p>The monolith's {@code BLUE(ItemName.BLUEBERRY)} — one favourite, and the nine blue bee types
     * are the reason a colour is a colour at all rather than a label.
     */
    BLUE("blueberry"),

    /**
     * Eight: {@code red, rascal, fire, rage, riley, demon, shy, love}.
     *
     * <p>The monolith's {@code RED(ItemName.STRAWBERRY)}.
     */
    RED("strawberry");

    private final List<String> favoriteTreats;

    BssBeeColor(String... favoriteTreats) {
        this.favoriteTreats = List.of(favoriteTreats);
    }

    /**
     * The treat names this colour prefers, in declaration order.
     *
     * <p>Immutable and unmodifiable, because {@link List#of} already is and a getter that handed back
     * a mutable copy would let a caller add a favourite and make every bee of this colour prefer a
     * treat {@code treat.yml} does not declare.
     *
     * <p>Answered through {@code List.contains}, which is what the monolith's
     * {@code favoriteTreats.contains(treat.getName())} did — a case-sensitive string equality on the
     * treat's slug. {@code treat.yml} declares {@code sunflower-seed}, {@code pineapple},
     * {@code blueberry} and {@code strawberry} in exactly this spelling.
     */
    public List<String> favoriteTreats() {
        return this.favoriteTreats;
    }

    /**
     * Whether {@code treatName} is one of this colour's favourites.
     *
     * <p>A method rather than only the list, for the reason {@code BssItemConfig.getToolsByName()}
     * is one: the feed service asks this question and has no business walking a list. {@code null} is
     * answered {@code false} rather than throwing, because the treat's name comes off a document that
     * a save from before this family existed can leave incomplete — and a treat with no name is not a
     * favourite of anything.
     */
    public boolean isFavoriteTreat(String treatName) {
        return treatName != null && this.favoriteTreats.contains(treatName);
    }

}