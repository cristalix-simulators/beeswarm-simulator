package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The flame-heat container's inputs. The monolith's
 * {@code dev.matswuuu.beeswarm.flame.configuration.FlameHeatProperties}.
 *
 * <h2><b>The buffs are {@link FlatStat}, and that is the one retyping in this slice.</b></h2>
 *
 * <p>The monolith's field initialiser was
 * {@code Map.of(RED_POLLEN, new PercentageStat(RED_POLLEN, 0.1F), BEE_ATTACK,
 * new PercentageStat(BEE_ATTACK, 0.02F))}, and the shipped {@code beeswarm/flame.yml} carried the
 * same two entries <b>commented out</b> — so the Java defaults are what actually ran.
 *
 * <p>On this platform both of those names are declared {@code type: flat} in
 * {@code configs/stat.yml} — {@code RED_POLLEN} at line 245 and {@code BEE_ATTACK} at line 195 —
 * and {@code dev.matswuuu.simulator.stat.Stat#canMerge} compares {@code getClass()}, verified with
 * {@code javap -c} against the resolved {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} jar
 * ({@code acb07578}):
 *
 * <pre>{@code
 *   public boolean canMerge(Stat other) {
 *       if (this.getClass() != other.getClass()) return false;      // the whole method
 *       return other.getName().equalsIgnoreCase(this.getName());
 *   }
 * }</pre>
 *
 * <p>and {@code SimulatorPlayer.getStatValue} is
 * {@code if (base.canMerge(providerStat)) value += providerStat.getValue(); } — <b>no {@code else},
 * no log, no throw</b>. A literal port would have started an effect that granted nothing at all,
 * silently, forever: a flame that heats the air and buffs nobody. This is the trap slice 33 found
 * in seventeen buffs, and {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes}
 * exists to make it impossible: the shipped YAML writes both as {@code type: flat}, the prefix is
 * listed in that test's {@code STAT_REFERENCING_PREFIXES}, and the guard fails the build if either
 * drifts from {@code stat.yml}.
 *
 * <p><b>Nothing is lost numerically.</b> {@code FlatStat} and {@code PercentStat} each hold a bare
 * {@code double value} and {@code getValue()} returns it unchanged, and both are read through
 * {@code BigNumber} arithmetic — {@code PollenManager} does
 * {@code value * getStatValue(RED_POLLEN)}, and every bee-attack reader does the same. The only
 * thing that changes is whether the buff merges at all.
 *
 * <h2>What is gone, and why</h2>
 *
 * <ul>
 *   <li><b>{@code localizedName}.</b> An i18n key; {@code AGENTS.md} says this project has no i18n
 *       layer and {@code BssEffectContainer} has no field for one — as on every other effect. The
 *       key is kept in {@code configs/flame.yml} as a comment so the asset side can find it.</li>
 *   <li><b>{@code shouldBeSaved} and {@code tickable}.</b> Not config: they are the same
 *       {@code false} and {@code true} for every flame and are written on the container by
 *       {@link FlameService#heatContainer}.</li>
 *   <li><b>The monolith's {@code restoreTime} flag.</b> The monolith set
 *       {@code setRestoringDuration(false)} here and
 *       {@code BssEffectService.refreshSimilar} is only consulted when it is {@code true}, so a
 *       flame-heat never refreshed a running stack. Kept as the same constant.</li>
 * </ul>
 *
 * <h2>{@code buffs} is a LIST here and a MAP on the container, and the key comes from the stat</h2>
 *
 * <p>The monolith's {@code FlameHeatProperties.buffs} was a {@code Map<String, Stat>} keyed by stat
 * name whose values <em>repeated that same name</em> — so the key was documentation, and a config
 * that misspelled it would have granted a buff under a name nothing reads. Every other stat-granting
 * config in this repository writes a list of {@code {type, name, value}} entries for exactly that
 * reason ({@code modifier.yml}, {@code armor.yml}, {@code amulet.yml}, {@code badge.yml}), and this
 * one does the same.
 *
 * <p>{@code BssEffectContainer.getBuffs()} is still a {@code Map<String, Stat>} because the effect
 * machinery indexes by name, and {@link FlameService#heatContainer} builds it from
 * {@link Stat#getName()} rather than from any key in this file. There is therefore exactly one place
 * a buff's name comes from, and it is the stat itself.
 */
@Data
public class FlameHeatProperties {

    /** The monolith's {@code "flame-heat"}, used as both the effect id and the default texture. */
    public static final String EFFECT_ID = "flame-heat";

    /** {@code RED_POLLEN} at {@code 0.1}, and {@code BEE_ATTACK} at {@code 0.02}. */
    public static final double RED_POLLEN_BUFF = 0.1D;

    public static final double BEE_ATTACK_BUFF = 0.02D;

    /**
     * The two buffs the monolith shipped, retyped to {@link FlatStat}.
     *
     * <p>A method rather than only a field initialiser because the test that proves the retyping
     * compares a default-built instance against what {@code stat.yml} declares, and it must do so
     * against a <em>fresh</em> map.
     *
     * <p>A new map on every call, never a shared one: {@code BssEffectService.start} enriches the
     * stats it is handed, and {@code BssEffect.toContainer} exists precisely because an effect's
     * buffs are copied before anything writes to them. A shared static map would hand every
     * player's running container the same two {@code Stat} instances.
     */
    public static List<Stat> defaultBuffs() {
        List<Stat> buffs = new ArrayList<>(2);
        buffs.add(flat(BeeStatNames.pollen(PollenColor.RED), RED_POLLEN_BUFF));
        buffs.add(flat(BeeStatNames.BEE_ATTACK, BEE_ATTACK_BUFF));
        return buffs;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /**
     * The container's texture, and the key {@code BssEffectService.refreshSimilar} matches on to
     * decide which running containers refresh each other. Never read for display — there is no i18n
     * layer — but load-bearing, so it defaults to {@link #EFFECT_ID} rather than to an empty
     * string.
     */
    private String texture = EFFECT_ID;

    /** The bonuses. See the class comment for the retyping and for why this is a list. */
    private List<@NotNull Stat> buffs = defaultBuffs();

    /**
     * How long one application lasts. {@code PT3S} in the shipped file — ISO-8601, because this
     * platform binds {@link Duration} through Jackson and {@code 3s} is Spring's relaxed spelling,
     * not {@code java.time}'s.
     */
    private Duration duration = Duration.ofSeconds(3L);

    /** How many stacks may run at once. {@code 20} in the shipped file. */
    private int maxAmount = 20;

}
