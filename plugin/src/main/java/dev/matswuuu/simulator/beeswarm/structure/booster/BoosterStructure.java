package dev.matswuuu.simulator.beeswarm.structure.booster;

import dev.matswuuu.simulator.beeswarm.effect.BssFieldEffect;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.structure.Structure;
import dev.matswuuu.simulator.beeswarm.structure.StructureType;
import dev.matswuuu.simulator.beeswarm.structure.config.StructureDefinition;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * The monolith's {@code dev.matswuuu.beeswarm.structure.booster.Booster}: a structure that also
 * implemented {@code FieldEffect}, and the <b>only</b> one of the six that did.
 *
 * <p>That is why this class exists. It is the one structure whose own definition <em>is</em> an
 * effect, so it carries a colour and knows how to turn itself into a
 * {@link dev.matswuuu.simulator.beeswarm.effect.BssFieldEffect}. Every other kind stays a plain
 * {@link Structure}.
 *
 * <h2>The buff is a {@link FlatStat}, and the value is not adjusted</h2>
 *
 * <p>The monolith's line was
 * {@code Map.of(StatName.POLLEN, new PercentageStat(StatName.POLLEN, 1))} — a
 * <b>{@code PercentageStat}</b>. {@code simulator.stat} declares {@code POLLEN} as {@code type: flat},
 * and this project has been bitten by that mismatch in every family: {@code Stat.canMerge} compares
 * {@code getClass()} by reference, so a {@code PercentStat} for a flat stat binds, validates, and is
 * <b>dropped with no exception and no log</b>.
 *
 * <p>Here the buff never reaches {@code canMerge}, because a field effect's {@code buffs} map is
 * empty by construction — {@link dev.matswuuu.simulator.beeswarm.effect.BssFieldEffect} puts its
 * stats in the container's {@code fieldBuffs} instead, precisely so they stay out of
 * {@code getStatValue}. So a literal port would not have been dropped; it would have been
 * <em>wrong in a quieter way</em>, and this is the argument for retyping anyway:
 *
 * <ol>
 *   <li><b>It is persisted.</b> {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectContainerDocument}
 *       stores {@code fieldBuffs} as {@code Map<String, StatDocument<?>>}, and the stat document
 *       records the class. A {@code PercentStat} written to Mongo comes back a {@code PercentStat},
 *       so a stat the catalogue calls an amount would display as {@code +100%} for the whole
 *       fifteen minutes — the same number, the wrong unit, on the player's stat screen.</li>
 *   <li><b>The value is the same either way, which is the trap.</b>
 *       {@code BssEffectMap.fieldBoost} sums {@code stat.getValue()} <em>raw</em>, and
 *       {@link dev.matswuuu.simulator.beeswarm.user.PollenManager} multiplies by
 *       {@code 1 + fieldBoost}. The monolith's {@code PercentageStat.multipliedValue()} was
 *       {@code value * multiplier == 1 * 1 == 1}, feeding the same {@code 1 + 1.0 == 2.0}. So the
 *       {@code +1} lives at the <em>read</em> site in both worlds and the buff value stays
 *       <b>1.0</b>.</li>
 *   <li><b>Which is the opposite of {@code booster.yml}.</b> The migrated stat boosters carry
 *       {@code monolith value - 1.0}, because there the monolith multiplied
 *       ({@code Stat.addMultiplier}) and this platform's {@code getStatValue} only ever adds. Here
 *       nothing multiplies and nothing adds 1 — the multiplier is explicit at the read — so
 *       subtracting 1.0 here would halve the booster's effect from 2× to 1×. Applying the
 *       {@code booster.yml} rule to this buff is the single most likely way to get this wrong.</li>
 * </ol>
 *
 * <p>{@code StructureBoosterWiringTest.everyBoosterBuffIsAFlatStatAndNotAPercentOne} and its
 * "and the value is still 1.0" half pin both, and mutating either fails.
 */
public class BoosterStructure extends Structure {

    /**
     * {@code "structure-booster-RED"}, the monolith's {@code "structure-booster-%s".formatted(color)}.
     *
     * <p>An effect id is the identity a player's map is indexed by and the key
     * {@link dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService#execute} stops before
     * restarting, so it is <b>per colour and not per structure</b>: the three booster NPCs share one
     * id each and pressing {@code booster-red} replaces the running red boost rather than stacking a
     * second one. That is the monolith's answer and it is kept verbatim.
     */
    private static final String EFFECT_ID_FORMAT = "structure-booster-%s";

    /**
     * Fifteen minutes, the monolith's {@code Duration.ofMinutes(15).toSeconds()}.
     *
     * <p>In <b>seconds</b>, because {@link dev.matswuuu.simulator.beeswarm.effect.BssEffect} takes
     * seconds and multiplies by a thousand in {@code durationMillis()} — the monolith did the same
     * multiplication in each of the four {@code getContainer()} call sites
     * ({@code .setDuration(getDuration() * 1000)}), and this port writes it once.
     */
    public static final double DURATION_SECONDS = 900.0;

    /**
     * The one buff, as the flat stat {@code simulator.stat} declares {@code POLLEN} to be.
     *
     * <p>A fresh instance per call, because {@link BssFieldEffect#toContainer(String)} copies the
     * buffs into the container and {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectService}
     * enriches them there; a shared one would be handed to every player who presses.
     */
    public static FlatStat flatBuff() {
        // The platform's FlatStat has a no-argument constructor and Lombok @Data setters, which is
        // what every other stat in this port builds - see SprinklerItemFactory.create for the
        // buff-carrying sibling.
        FlatStat buff = new FlatStat();
        buff.setName(BeeStatNames.POLLEN);
        buff.setValue(POLLEN_BUFF);
        return buff;
    }

    /**
     * The buff: {@code POLLEN +1}, read raw and added to 1 by the collection funnel, so the field
     * pays double pollen for as long as the container lives.
     *
     * <p>The monolith's value was the int {@code 1} widened to a {@code float} stat; this is a
     * {@code double} because {@link FlatStat} has no float constructor, and the two are the same
     * number.
     */
    public static final double POLLEN_BUFF = 1.0;

    private final FieldColor color;

    /**
     * @param cooldownMillis milliseconds, not seconds - {@link StructureDefinition} owns the only
     *                       unit conversion in the slice and
     *                       {@link dev.matswuuu.simulator.beeswarm.field.FieldColor} is not where
     *                       that fact lives
     */
    public BoosterStructure(StructureType type, String id, String point,
                            long cooldownMillis, FieldColor color) {
        super(type, id, point, cooldownMillis);
        this.color = Objects.requireNonNull(color, "color");
    }

    /** The field colour this booster boosts, and the one half of its rule that is not a cooldown. */
    public FieldColor getColor() {
        return this.color;
    }

    /** The monolith's {@code "structure-booster-%s".formatted(color)}. */
    public String getEffectId() {
        return EFFECT_ID_FORMAT.formatted(this.color);
    }

    /**
     * This structure as the field effect it is — the monolith's {@code Booster implements FieldEffect},
     * which is what let {@code PlayerPressBoosterListener} pass the structure straight to
     * {@code FieldEffectManager.execute}.
     *
     * <p>Every field of the monolith's {@code Booster} that was an effect property is here:
     * {@code effectId} and {@code duration} from the constants above, {@code buffs} from
     * {@link #POLLEN_BUFF}, and the three defaults {@link BssFieldEffect} already carries —
     * {@code texture} empty (the container takes {@code color-field}), {@code maxAmount} unbounded,
     * and {@code shouldBeSaved} true.
     *
     * <p>A fresh instance per press rather than a shared field, because
     * {@link BssFieldEffect#toContainer(String)} copies the buffs and the container keeps them; one
     * shared effect would be handed to {@code getStatValue}'s enrichment path by every player who
     * presses, and {@link dev.matswuuu.simulator.beeswarm.effect.BssEffectService}'s class comment
     * is the argument for why that copy is what makes the container own its own stats.
     */
    public BssFieldEffect toFieldEffect() {
        BssFieldEffect effect = new BssFieldEffect();
        effect.setEffectId(getEffectId());
        effect.setDurationSeconds(DURATION_SECONDS);
        effect.setShouldBeSaved(true);
        effect.setRestoringDuration(false);
        Map<String, Stat> buffs = new LinkedHashMap<>();
        buffs.put(BeeStatNames.POLLEN, flatBuff());
        effect.setBuffs(buffs);
        return effect;
    }
}