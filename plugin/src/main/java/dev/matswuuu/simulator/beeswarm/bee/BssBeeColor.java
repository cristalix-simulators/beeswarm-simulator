package dev.matswuuu.simulator.beeswarm.bee;

/**
 * A bee type's colour — the monolith's nested {@code dev.matswuuu.beeswarm.bee.data.Bee.Color},
 * all three constants and in its order.
 *
 * <p><b>It is not {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor}, and it cannot be.</b>
 * That enum is the eight pollen stats the platform composes names from, and it has no
 * {@code COLORLESS}: a bee's colour picks which <em>treats</em> it likes, while a pollen colour picks
 * which stat names exist. Sharing one enum would have put a fourth meaning on a frozen type and made
 * {@code COLORLESS} look like a pollen colour with no stat.
 *
 * <h2>What the colour is <em>for</em> here, and what is not yet carried</h2>
 *
 * <p>The monolith's constant carried two fields: a localized name, and
 * {@code List<String> favoriteTreats} —
 * {@code COLORLESS(sunflower-seed, pineapple)}, {@code BLUE(blueberry)},
 * {@code RED(strawberry)}. The treats are read by {@code BeeService.getFeedXp} and
 * {@code BeeService.feed}, both on the feeding path, and <b>no treat exists on this platform</b>:
 * {@code beeswarm/item/treat.yml} is {@code deferred | later} in the migration tool's table and
 * {@code item.base.treat} has no registered prefix. Carrying three treat names as a field nothing
 * reads would be a claim the tree cannot back, so it is not carried and the feeding wave adds it
 * beside {@code treat.yml}.
 *
 * <p>So this enum is currently pure data: it is bound from {@code bee.yml}, it is what
 * {@code BssBeeType#getColor()} returns, and nothing branches on it. That is stated rather than
 * dressed up, because a three-valued enum nothing reads is a fact and an invented use for it would
 * not be.
 */
public enum BssBeeColor {

    /** No colour. Twenty-one of the thirty-seven shipped bee types. */
    COLORLESS,

    /** Eight: {@code bumble, cool, bubble, bucko, frosty, diamond, ninja, vicious}. */
    BLUE,

    /** Eight: {@code red, rascal, fire, rage, riley, demon, shy, love}. */
    RED

}