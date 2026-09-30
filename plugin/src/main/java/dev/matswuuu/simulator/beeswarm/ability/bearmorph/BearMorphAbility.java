package dev.matswuuu.simulator.beeswarm.ability.bearmorph;

import dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * {@code black-bear-morph}, {@code brown-bear-morph}, {@code panda-bear-morph},
 * {@code polar-bear-morph} and {@code science-bear-morph}: five bear skins, five buff sets, and
 * the one ability family whose buffs the monolith declared as {@code multiplier} rather than
 * {@code value}. Ported from the monolith's
 * {@code hive.bee.ability.bearmorph.BearMorphAbility}.
 *
 * <h2>{@code getContainer()} is gone, and so is the {@code skin} behaviour</h2>
 *
 * <p>The monolith overrode {@code getContainer()} to build a {@code StackableEffectContainer} on
 * every call and reset its clock, and {@code GamePlayerCollectBearMorphTokenListener} pushed the
 * {@code skin} string to the client so the player's model changed. Both are gone: the container is
 * the effect system Wave 3 brings, and the skin is a client-payload concern this repository has no
 * channel for — {@code BssTool.pattern} is opaque for the same reason.
 *
 * <p>What remains is {@link #skin} as a config string, because it is the only thing that
 * distinguishes the five entries from each other and a balance pass would otherwise have nothing
 * to read. Nothing renders it yet.
 *
 * <h2>Every buff here was a multiplier, and a multiplier does not exist on this platform</h2>
 *
 * <p>This is the file {@link AbstractBoostAbility}'s class comment is about. All fifteen buffs were
 * declared {@code type: percentage, multiplier: m}; {@code dev.matswuuu.simulator.stat.Stat} has
 * only {@code value}, and both of its concrete subclasses <em>add</em> on merge. So every one
 * became {@code defaultValue × (m − 1)}:
 *
 * <pre>{@code
 *     POLLEN        m=2    default 1.0  ->  flat    1.0     (1.0 -> 2.0)
 *     BEE_POLLEN    m=2    default 1.0  ->  flat    1.0
 *     TOOL_POLLEN   m=2    default 1.0  ->  flat    1.0
 *     BOMB_POLLEN   m=2    default 1.0  ->  flat    1.0
 *     BEE_ATTACK    m=2    default 1.0  ->  flat    1.0
 *     MOVE_SPEED    m=1.07 default 0.3  ->  percent 0.021  (0.3 -> 0.321)
 *     DEFENSE       m=1.5  default 0.0  ->  percent 0.0    <- dead in the monolith too
 *     CRITICAL_CHANCE m=1.1 default 0.0 ->  percent 0.0    <- dead in the monolith too
 *     CRITICAL_POWER m=2   default 0.0  ->  percent 0.0    <- dead in the monolith too
 *     INSTANT_CONVERSION     m=1.1 default 0.0 -> percent 0.0
 *     INSTANT_BOMB_CONVERSION m=1.1 default 0.0 -> percent 0.0
 * }</pre>
 *
 * <p>Three of the fifteen are zero, and they were zero in the monolith as well: the monolith's
 * {@code StatUtil.merge} does {@code playerStat.sum(stat.value * stat.multiplier * m)} and then
 * {@code playerStat.addMultiplier(stat.multiplier)}, and a stat whose own {@code value} is
 * {@code 0} stays {@code 0} however many times its multiplier is raised. They are carried as
 * {@code 0.0} rather than dropped, because a table that silently omits three buffs is worse than
 * a table that shows three zeroes.
 *
 * <p><b>The conversion is exact only at the stat's declared default.</b> {@code ×2} is a relative
 * bonus and this platform's stats are absolute, so a player already holding twice the default
 * {@code POLLEN} from an amulet receives the same {@code +1.0} the fresh player does rather than
 * another doubling. Every bear declares {@code maxAmount: 1}, so the boosts do not stack with each
 * other; they compose with other sources differently, and that is the price of a {@code Stat} with
 * no multiplier. {@code configs/ability.yml} says the same thing where a reader of the numbers
 * will find it.
 *
 * <p>{@code DEFENSE} deserves its own line: the monolith typed it {@code progressive}, a type
 * whose {@code sum} saturates towards 1 and which
 * {@link dev.matswuuu.simulator.beeswarm.stat.ProgressiveStatDefinition} documents as <b>not
 * bindable from YAML at all</b> — {@code StatDefinitionMixin} hardcodes its own
 * {@code @JsonSubTypes} list and never consults the registry. It could not have been carried over
 * under any type, and it is {@code percent} here because that is what
 * {@code simulator.stat} declares for it.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BearMorphAbility extends AbstractBoostAbility {

    /**
     * The client model key — {@code blackbear}, {@code brownbear}, {@code pandabear},
     * {@code polarbear}, {@code sciencebear}. Opaque to this server: nothing renders it, and the
     * packet that would carry it does not exist. See the class comment.
     */
    private String skin;
}
