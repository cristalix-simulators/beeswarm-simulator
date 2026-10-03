package dev.matswuuu.simulator.beeswarm.hive.slot;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;

/**
 * The species half of a hive slot's view: what the slot's bee <em>is</em>. The monolith's
 * {@code dev.matswuuu.beeswarm.data.entity.bee.BeeTypeData}, built by {@code HiveSlotMenu.open}.
 *
 * <p>Every field is a straight read off {@link BssBeeType}, which is {@code configs/bee.yml} — so
 * this is the config the client renders against, relayed. It is not a second copy of the catalogue
 * and nothing here computes anything.
 *
 * <h2>The three amounts are {@link Integer}, not {@code int}, and that is deliberate</h2>
 *
 * <p>{@code BssBeeType} declares {@code gatherAmount}, {@code productionAmount} and {@code damage} as
 * boxed {@link Integer} with a default of {@code 1}, because that is what the YAML binds and a
 * species that omits one must not silently become a zero. Narrowing them here to {@code int} would
 * have to invent a value for the null case, and the two numbers the hive actually pays from —
 * {@code productionAmount} through {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} and
 * {@code gatherAmount} through {@code BeeGatherAmountSource} — are read from the catalogue, never
 * from here. So a null in this record is a species that omitted a number, and it serialises as
 * {@code null} rather than as a lie.
 *
 * <h2>{@code color} and {@code rarity} are the platform's enums, not the monolith's</h2>
 *
 * <p>The monolith wrote {@code BeeColor.valueOf(beeType.getColor().name())} and the same for
 * {@code Rarity} — an enum-to-enum copy through {@code name()}, which exists only because the two
 * sides declared separate enum types. {@link dev.matswuuu.simulator.beeswarm.bee.BssBeeColor} and
 * {@link BssBeeRarity} <em>are</em> the catalogue's types, so the copy is gone and the enum name on
 * the wire is this project's, not the monolith's. The constant names were kept identical when the
 * families were ported, so the string a client reads is the same one either way.
 */
public record HiveSlotBeeTypeData(String name,
                                  dev.matswuuu.simulator.beeswarm.bee.BssBeeColor color,
                                  BssBeeRarity rarity,
                                  Integer damage,
                                  Integer gatherAmount,
                                  Integer productionAmount) {

    /** The catalogue's own entry, unrelayed arithmetic. */
    public static HiveSlotBeeTypeData of(BssBeeType beeType) {
        return new HiveSlotBeeTypeData(beeType.getName(), beeType.getColor(), beeType.getRarity(),
                beeType.getDamage(), beeType.getGatherAmount(), beeType.getProductionAmount());
    }

}
