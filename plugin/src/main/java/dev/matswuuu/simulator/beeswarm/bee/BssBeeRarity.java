package dev.matswuuu.simulator.beeswarm.bee;

/**
 * A bee type's rarity — the monolith's {@code dev.matswuuu.beeswarm.data.rare.Rarity}, verbatim,
 * all eight constants and in its order.
 *
 * <p>It is the whole of what makes an egg roll: {@link BssEggDefinition#getRarity()} names one and
 * {@code BssEggHatchService} picks a bee type of that rarity, which is the monolith's
 * {@code EggManager.getRandomBeeType(Rarity)} reached as {@code egg._getRarity()}.
 *
 * <h2>{@link #UNCOMMON} is declared and unused, on purpose</h2>
 *
 * <p>The monolith's enum had eight constants and its {@code beeType.yml} used seven:
 * {@code CONFIG}/no — {@code COMMON, RARE, EPIC, LEGENDARY, MYTHIC, EVENT, SECRET}. {@code UNCOMMON}
 * is in neither of the four shipped eggs, and it is declared here anyway, for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.stat.PollenColor} declares all eight of its values: an
 * undeclared constant would make "this rarity is not a thing" indistinguishable from "this rarity is
 * a typo", and the enum is the thing that has to be exhaustive for Jackson to bind it.
 *
 * <p>Declaring it is safe because nothing can roll it by accident. An egg naming
 * {@code rarity: UNCOMMON} binds and validates — the value is a real constant — and then
 * {@code BssEggHatchService} finds no bee type of that rarity and <b>refuses the hatch</b> rather
 * than throwing out of an empty {@code RandomUtil.getRandomElement}, which is what the monolith's
 * own code would have done. That refusal is the point: it is a config defect that says so.
 *
 * <p><b>The rarity ladder is also the order the monolith sorted bee types in</b> —
 * {@code BeeService.getBeeTypes()} was {@code beeTypes.sort(Comparator.comparing(BeeType::getRarity))}
 * — and {@link BssBeeTypeConfig#getBeeTypesByRarity()} returns a list in this enum's order for the
 * same reason.
 */
public enum BssBeeRarity {

    /** {@code basic}. One of the twenty, and the only {@code COMMON} bee type. */
    COMMON,

    /** Declared, shipped by no bee type and named by no egg. See the class comment. */
    UNCOMMON,

    /** Nine bee types: {@code bomber, brave, bumble, cool, hasty, looker, red, rascal, stubborn}. */
    RARE,

    /** Eleven: {@code bubble, bucko, commander, demo, exhausted, fire, frosty, honey, rage,
     * riley, shocked}. */
    EPIC,

    /** Eight: {@code baby, carpenter, demon, diamond, lion, music, ninja, shy}. */
    LEGENDARY,

    /** One: {@code vector}, carrying {@code productionAmount: 52}. */
    MYTHIC,

    /**
     * Five: {@code bear, gummy, photon, vicious, flower}.
     *
     * <p>The only rarity besides {@link #SECRET} whose bees a transform has to give back, because
     * {@code certain-egg-<name>} is the only way to obtain one. See
     * {@code BssEggHatchService}.
     */
    EVENT,

    /** Two: {@code love, easter}. */
    SECRET

}