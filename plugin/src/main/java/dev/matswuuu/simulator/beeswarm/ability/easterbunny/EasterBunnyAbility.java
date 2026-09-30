package dev.matswuuu.simulator.beeswarm.ability.easterbunny;

import dev.matswuuu.simulator.beeswarm.ability.AbstractAbility;
import dev.matswuuu.simulator.stat.Stat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.bukkit.entity.Rabbit;

import java.util.List;
import java.util.Map;

/**
 * {@code easter-bunny}: scatter three kinds of rabbit around the player, each carrying its own
 * buffs while it lives. Ported from the monolith's
 * {@code hive.bee.ability.easterbunny.EasterBunnyAbility}.
 *
 * <h2>The only ability with stat buffs outside {@code buffs}</h2>
 *
 * <p>{@link #bunnies} is a list of {@link Bunny} records, and each one's {@code buffs} is a
 * {@code Map<String, Stat>} that reaches {@link
   dev.matswuuu.simulator.beeswarm.ability.AbstractBoostAbility#getBuffs()}
 * only conceptually: this is a plain {@link AbstractAbility}, not a boost, so
 * {@link #buffs()} answers {@link Map#of()} and {@code ConfigResourcesTest}
 * reaches the six buffs by descending into the list rather than into a map field. That is also
 * why the {@code easter-bunny} prefix is in the stat-referencing prefixes list: the collector
 * walks lists and maps and stops at a {@code Stat}, and a {@code Bunny} holding two bare doubles
 * would have bound, validated and granted nothing while the guard looked at zero references.
 *
 * <p>Four of the six are retyped: {@code POLLEN}, {@code BEE_POLLEN}, {@code BOMB_POLLEN} and
 * {@code HONEY_PER_POLLEN} are all {@code percentage} in the monolith and all {@code flat} in
 * {@code simulator.stat}. {@code HONEY_PER_POLLEN} is the one worth singling out, because it is
 * read by {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} rather than by a
 * gather: a gold rabbit adds {@code +0.03} to the honey a bee's pollen is worth, and a
 * {@code PercentStat} for it would have been dropped against the player's {@code FlatStat}.
 *
 * <h2>What is not portable is the rabbit</h2>
 *
 * <p>{@code SpawnBeeAbilityListener} lives in the {@code mod} module and spawns the entity, and
 * {@code GamePlayerCollectTokenEasterBunnyEventListener} ticked their lifetime on the server. The
 * file itself is under the monolith's {@code celebration/easter/} tree, so this is event content
 * that happened to be granted by a bee type; the data is worth having, the spawning is Wave 5's
 * and belongs to {@code EventService}.
 *
 * <p>{@link Bunny#type()} is {@link Rabbit.Type} and stays so — {@code BROWN}, {@code BLACK} and
 * {@code GOLD} are the only three the monolith used, they are vanilla, and re-declaring them would
 * be a second vocabulary for the same three things.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EasterBunnyAbility extends AbstractAbility {

    /** The three rabbit kinds, and what each one buffs while it lives. */
    @NotEmpty
    private List<@Valid @NotNull Bunny> bunnies = List.of();

    /** Blocks around the player the rabbits are scattered in. {@code 4}. */
    private double radius;

    /**
     * How long a rabbit lives at bee level zero. {@code 10000}.
     *
     * <p>Milliseconds, unlike {@link #getDuration()} — the same split {@code water} has, and for
     * the same reason: the monolith wrote {@code 10000} here and {@code lifetimePerLevel: 500}
     * beside it and let the listener decide what to do with it.
     */
    private long lifetime;

    /** Milliseconds added to a rabbit's life per bee level. {@code 500}. */
    private long lifetimePerLevel;

    /** A rabbit's whole life at bee level zero, in milliseconds. */
    public long lifetimeMillis(int beeLevel) {
        return lifetime + lifetimePerLevel * beeLevel;
    }

    /**
     * One rabbit kind and its buffs. A record because it is two immutable facts and nothing binds
     * it separately.
     *
     * @param buffs keyed by stat name, as everywhere else in this catalogue
     */
    public record Bunny(Rabbit.Type type, Map<String, Stat> buffs) {
    }
}
