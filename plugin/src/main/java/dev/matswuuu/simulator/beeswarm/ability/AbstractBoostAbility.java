package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.simulator.beeswarm.ability.bearmorph.BearMorphAbility;
import dev.matswuuu.simulator.beeswarm.ability.bomb.Bomb;
import dev.matswuuu.simulator.beeswarm.ability.mark.Mark;
import dev.matswuuu.simulator.beeswarm.ability.soul.SoulReaperAbility;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * An ability that grants stat buffs for its duration. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.bee.ability.AbstractBoostAbility}, minus the {@code StackableEffect}
 * it implemented and minus the {@code EffectContainer} it could hand out.
 *
 * <p>Four of the eighteen: {@link Bomb}, {@link BearMorphAbility}, {@link Mark} and
 * {@link SoulReaperAbility}.
 *
 * <h2>{@code buffs} is the only part of an ability this wave can do anything with</h2>
 *
 * <p>The monolith's {@code StackableEffectContainer} is what made a boost real: it held the buffs,
 * a duration, a stack count and a "should it be saved" flag, and
 * {@code EffectContainer.apply(user, m)} merged them through {@code StatUtil.merge} and ticked the
 * clock down on a schedule. None of that exists here, and the reason is not that it was skipped —
 * it is that applying it needs the <em>same</em> Wave 3 token system {@link AbstractAbility}'s class
 * comment names: a boost in the monolith only ever became an effect when a token carrying it was
 * collected, and {@code TokenService} is the thing that decides that.
 *
 * <p>What is ported, then, is the half that can be <b>wrong</b> without anything running: the
 * numbers and, above all, each buff's stat type. {@link #buffs} is a real
 * {@code Map<String, Stat>}, so {@code ConfigResourcesTest.statReferencesMatchTheDeclaredStatTypes}
 * walks it and fails the build when a buff names a stat {@code simulator.stat} does not declare, or
 * declares with the other type — the failure that is otherwise invisible, because
 * {@code Stat.canMerge} compares {@code getClass()} and a {@code PercentStat} offered to a
 * {@code flat} stat is dropped with no exception and no log.
 *
 * <h2>Six of the forty-one buffs had to be retyped, and three came out empty</h2>
 *
 * <p>Two separate conversions happened at the config level, both documented at length in
 * {@code configs/ability.yml}:
 *
 * <ul>
 *   <li><b>The type.</b> The monolith's {@code type: percentage} on {@code POLLEN},
 *       {@code BEE_POLLEN}, {@code TOOL_POLLEN}, {@code BOMB_POLLEN} and {@code BEE_ATTACK} — all
 *       {@code percentage} on its side, all {@code flat} in {@code simulator.stat} — would have
 *       bound, validated and granted nothing. They are {@code flat} here.</li>
 *   <li><b>The arithmetic.</b> <b>Only {@code bearMorph.yml} used {@code multiplier}, and the
 *       platform's {@code Stat} has no multiplier to hold it.</b> The monolith's {@code Stat} had
 *       {@code value} and a separate {@code multiplier} (default {@code 1}, and
 *       {@code setMultiplier} clamps it to {@code >= 1}), and {@code StatUtil.merge} did both
 *       {@code playerStat.sum(stat.value * stat.multiplier * m)} and
 *       {@code playerStat.addMultiplier(stat.multiplier)}. {@code dev.matswuuu.simulator.stat.Stat}
 *       has only {@code value}, and both {@code PercentStat.merge} and {@code FlatStat.merge} add.
 *       So every {@code multiplier: m} became {@code defaultValue * (m - 1)} — the same
 *       "minus 1.0 because the monolith multiplied and this platform adds" the booster slice
 *       applied — which is <b>exact for a player at the stat's declared default and a fixed delta
 *       for anyone else</b>. Three of the fifteen bear buffs land on {@code 0.0} because their stat
 *       defaults to {@code 0.0} and were therefore dead in the monolith too:
 *       {@code DEFENSE} on {@code panda-bear-morph}, and {@code CRITICAL_CHANCE} and
 *       {@code CRITICAL_POWER} on {@code polar-bear-morph}. They are carried as {@code 0.0} rather
 *       than dropped, so the table still says what the monolith said.</li>
 * </ul>
 *
 * <p>{@code maxAmount} is the monolith's stack cap and its only other field. It is not consumed:
 * nothing stacks an effect yet.
 *
 * <h2>{@code effectId} and {@code texture} were the ability's own name</h2>
 *
 * <p>Both were {@code return name;} in the monolith, and both fed a client-side effect widget
 * that has no counterpart here. Dropping them loses nothing a caller can observe, and keeping them
 * as fields would have meant a second place for a name that already has to agree with
 * {@code beeType.yml}.
 *
 * <p><b>Only {@code soul-reaper} ships with neither a buff nor a cap</b> — see
 * {@link SoulReaperAbility}.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class AbstractBoostAbility extends AbstractAbility {

    /**
     * The buffs, keyed by stat name exactly as the monolith keyed them. Insertion-ordered, and
     * validated rather than defaulted: a {@code null} value would make
     * {@code ConfigResourcesTest}'s collector skip it and {@link #buffs()} hand back a map with a
     * hole in it.
     */
    @NotNull
    @Valid
    private Map<@NotNull String, @NotNull Stat> buffs = new LinkedHashMap<>();

    /**
     * The stack cap. {@code 0} when the file declares none, which is the monolith's
     * {@code int} default and is the case for {@code soul-reaper} alone — see
     * {@link SoulReaperAbility}.
     */
    private int maxAmount;

    /**
     * {@inheritDoc}
     *
     * <p>Overridden rather than left to the base's {@code Map.of()} default so the two answers
     * cannot differ: the field is {@link LinkedHashMap}, and a caller that got a copy from one
     * answer and the live map from the other would see the effect applier adding to a snapshot.
     */
    @Override
    public Map<String, Stat> buffs() {
        return Map.copyOf(buffs);
    }
}