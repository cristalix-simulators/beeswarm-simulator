package dev.matswuuu.simulator.beeswarm.ability;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.util.WeightedRandomPicker;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The ability catalogue and the one selection rule. The monolith's
 * {@code dev.matswuuu.beeswarm.hive.bee.ability.AbilityService}, with three of its four methods
 * gone because they belong to Wave 3.
 *
 * <h2>What is here: the registry and {@link #select}</h2>
 *
 * <p>{@code AbilityService} had four methods. {@code getJson} and {@code getJsonClass} were
 * {@code JsonManager} boilerplate for the client's description screens; {@code createToken} built a
 * {@code Location}, added the player to {@code ability.getAvailablePlayers()} and pushed
 * {@code MessageChannel.HIVE_BEE_TOKEN_SPAWN} — a token, and the reason
 * {@link AbstractAbility}'s class comment says an ability is not portable without
 * {@code TokenService}. {@link #select} is the fourth, and it is pure:
 *
 * <pre>{@code
 *     var abilities = bee.getAbilities().values().stream()
 *             .filter(v -> v.getType() == type || v.getType() == OTHER)
 *             .filter(v -> bee.isGifted() || !v.isGifted())
 *             .toList();
 *     return abilities.isEmpty() ? null : new ProbabilityMap<AbstractAbility>(abilities).get();
 * }</pre>
 *
 * <p>Both filters and the weighted draw, unchanged. Only the receiver moved: the monolith read the
 * ability map off a {@code Bee}, and {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry}
 * has {@code type}, {@code level} and {@code bond} and no ability map, because {@code beeType.yml}
 * is not ported. So {@code bee} is two parameters — {@link #select(Collection, AbilityType, boolean)}
 * — and the deferred bee-type slice passes {@code entry'sAbilities()} and {@code entry.isGifted()}.
 *
 * <h2>Why it indexes by name and rejects a duplicate</h2>
 *
 * <p>The monolith keyed a bee's abilities by name and looked them up by name, so a name that
 * appeared twice across {@code hive.bee.abilities} was simply whichever file bound last — the same
 * silent-collision class the armour and amulet slices found and this repository has been bitten by
 * repeatedly. {@link #byName()} throws instead, and it is called from the constructor, so a
 * duplicated name is a failure at the point the service is built rather than an ability no bee can
 * reach.
 *
 * <p>It reads its suppliers lazily, and that is not an optimisation.
 *
 * <p>{@link ConfigSupplier#get()} is only safe after {@code ConfigurationService.reload()}, and
 * {@code AbilityService} is built in {@code registerBeans()} — after {@code preInit()}, which is
 * where the config module reloads. So the constructor is safe, and reading a supplier at
 * <em>construction</em> would break the {@code onReload} contract the rest of the config surface
 * relies on: a reload must be visible without rebuilding the service. Every read therefore goes
 * through {@link #byName()}, which is a method rather than a field, and is called once per
 * selection.
 *
 * <h2>{@link #select} builds its picker, and that is not a style choice</h2>
 *
 * <p>The draw is {@link WeightedRandomPicker}, simulator-core's, and the two reasons it is that one
 * rather than a picker of our own are recorded rather than rediscovered.
 *
 * <p><b>The weighted map has to be keyed by the ability, not by the slot's weight.</b> The monolith's
 * picker had a {@code Collection<? extends Probable>} constructor, and it seeds itself with
 * {@code objects.put(sum, (T) entry)} — an unchecked cast inserted by {@code Map.put}. With {@code T}
 * a <em>supertype</em> of the elements that cast throws {@code ClassCastException: ProbableAbility
 * cannot be cast to AbstractAbility} on the first entry, not at the return. The monolith got away
 * with it because its {@code getAbility} streamed {@code bee.getAbilities().values()}, so {@code T}
 * and the element type were the same class; this port has to pair an ability with the <em>bee's</em>
 * weight for it, which makes them different classes by construction.
 * {@link WeightedRandomPicker}'s {@code (Iterable, ToDoubleFunction)} constructor would have the same
 * problem in a different place — it collects into a {@code HashMap}, so the key would be the
 * {@code Probable}, not the ability. So the map is built here, keyed by the ability, and handed to
 * {@link WeightedRandomPicker}'s {@code Map} constructor, which needs no cast at all.
 *
 * <p><b>Its {@code Map} constructor keeps the map's own iteration order</b>, which is why this is a
 * {@link LinkedHashMap} and not any other {@code Map}: the weights arrive in slot order, the picker
 * walks them in that order, and the cumulative axis is built in the order a reader would expect.
 * (Order does not change the distribution — every entry's share is its weight over the total however
 * the entries are permuted — so this is legibility, not correctness.)
 *
 * <h2>The non-positive filter is replicated here, and that is load-bearing</h2>
 *
 * <p>Neither picker skips the same set of weights. {@code ProbabilityMap} dropped every entry whose
 * weight was <b>not positive</b> — {@code if (probability > 0)} — so a zero weight meant "never" and
 * so did a negative one, and an all-zero roster left the map empty rather than throwing.
 * {@link WeightedRandomPicker} is deliberately stricter: {@code pick()} skips a literal
 * {@code 0.0}, but its constructor <b>throws</b> {@link IllegalArgumentException} on a negative
 * weight ({@code "Probability must be finite and non-negative"}) and on a total of zero
 * ({@code "Total probability must be positive"}).
 *
 * <p>{@link AbilitySlot#getProbability()} is a bare {@code double} off a {@code beeType.yml} that is
 * not ported yet, so a negative weight is reachable and an all-zero roster is reachable
 * ({@code beeType.yml} omits {@code probability} for several entries, and an omitted {@code double}
 * is {@code 0.0}). So {@link #select} applies the {@code > 0} filter itself, before the picker is
 * constructed, and returns {@code null} when nothing survives. That reproduces the old behaviour
 * exactly, including the case the monolith's own guard caught: a bee whose every eligible ability has
 * probability 0 declines, and does not throw out of the tick.
 */
public class AbilityService {

    private final List<AbilityKindConfig> kinds;

    /**
     * @param kinds every ability config, in registration order. Eighteen of them; see
     *              {@link AbilityConfig} for why there is one per kind rather than one bean
     *              holding all thirty-five entries.
     */
    public AbilityService(List<AbilityKindConfig> kinds) {
        this.kinds = List.copyOf(Objects.requireNonNull(kinds, "kinds"));
        // Fail here rather than at the first selection. byName() is cheap and total, so this is a
        // full validation of the catalogue at construction: an ability with a blank name, or two
        // with the same one, is caught while the composition root is still building.
        byName();
    }

    /**
     * One kind's config, paired with the kind name so an error message can say which prefix is
     * wrong. The pairing lives here rather than on {@link AbilityConfig#kind()} alone because the
     * prefix is what a reader of a boot log has in front of them.
     *
     * @param kind   the prefix's last segment, which must equal {@code config.getKind()}
     * @param config the registered supplier for that prefix
     */
    public record AbilityKindConfig(String kind, ConfigSupplier<? extends AbilityConfig> config) {

        public AbilityKindConfig {
            Objects.requireNonNull(kind, "kind");
            Objects.requireNonNull(config, "config");
        }
    }

    /**
     * Every ability in the catalogue, keyed by name, in {@link AbilityConfig} registration order —
     * which is the order {@code configs/ability.yml} documents and not alphabetical.
     *
     * @throws IllegalStateException if two kinds declare the same name, or an ability has none
     */
    public Map<String, AbstractAbility> byName() {
        Map<String, AbstractAbility> byName = new LinkedHashMap<>();
        for (AbilityKindConfig kind : this.kinds) {
            String declared = kind.config().get().kind();
            if (!kind.kind().equals(declared)) {
                throw new IllegalStateException("Ability kind '" + kind.kind() + "' is registered at "
                        + "a prefix whose last segment is not its own: the config declares '"
                        + declared + "'. One name for the prefix and one for the bean is two things "
                        + "that can drift; AbilityConfig.kind() has to return the prefix's segment.");
            }
            for (AbstractAbility ability : kind.config().get().getAbilities()) {
                if (ability == null) {
                    throw new IllegalStateException("Ability kind '" + kind.kind() + "' holds a null "
                            + "entry; @NotNull admits a null list element at bind time and this is "
                            + "where it becomes an index that cannot answer");
                }
                AbstractAbility previous = byName.put(ability.getName(), ability);
                if (previous != null) {
                    throw new IllegalStateException("Two abilities in simulator.beeswarm.ability.* "
                            + "are named '" + ability.getName() + "': one in kind '" + previous.kind()
                            + "' and one in '" + ability.kind() + "'. The monolith let the file that "
                            + "bound last win; here the ability a bee can never reach is a boot "
                            + "failure instead.");
                }
            }
        }
        return Collections.unmodifiableMap(byName);
    }

    /** How many kinds are registered. Eighteen; a test pins it, because a typo loses a whole file. */
    public int kindCount() {
        return this.kinds.size();
    }

    /** The kinds, in registration order. */
    public List<AbilityKindConfig> kinds() {
        return this.kinds;
    }

    /** An ability by name, or {@code null}. A name nothing declares is an absent ability. */
    public AbstractAbility byName(String name) {
        return byName().get(name);
    }

    /**
     * The one weighted draw, verbatim from the monolith's {@code AbilityService.getAbility}.
     *
     * @param slots     the abilities this bee carries, with their probabilities and their
     *                  {@code gifted} flags — the {@code beeType.yml} {@code abilities} map, which
     *                  is not ported
     * @param type      what the player is doing; see {@link AbilityType}
     * @param beeGifted whether <em>the bee</em> is gifted, which is the filter's second clause and
     *                  is not the ability's own {@code gifted} flag
     * @return the chosen ability, or {@code null} when nothing matches — the monolith's
     * {@code abilities.isEmpty() ? null : …}, and what makes a bee decline rather than fly out for
     *         nothing
     */
    public AbstractAbility select(Collection<AbilitySlot> slots, AbilityType type, boolean beeGifted) {
        // Put EVERY eligible weight, unfiltered, and filter to positive only afterwards. That is the
        // order ProbabilityMap.Builder imposed, because its builder keyed a HashMap on the ability
        // and ProbabilityMap dropped the non-positive entries when it read that map — so when two
        // slots name one ability the LAST weight is the one that decides, and a last weight of 0
        // made the ability unreachable. Filtering as we went would let an earlier positive weight
        // survive that last write and resurrect the ability. A beeType.yml `abilities` map keyed by
        // name cannot produce two slots for one ability, so this is fidelity rather than a live
        // case, and it costs nothing to keep.
        Map<AbstractAbility, Double> weights = new LinkedHashMap<>();
        // Counted here rather than read off the map, because the picker exposes no size and by the
        // time the non-positive weights below are dropped the two cases are indistinguishable - "no
        // eligible ability" and "one eligible ability that never fires" both leave an empty map.
        int eligible = 0;
        for (AbilitySlot slot : slots == null ? List.<AbilitySlot>of() : slots) {
            if (slot == null) {
                continue;
            }
            AbstractAbility ability = byName().get(slot.abilityName());
            // A slot naming an ability no kind declares is skipped rather than thrown on: the
            // monolith's stream started from bee.getAbilities().values(), so it could only ever
            // see declared abilities, and a beeType.yml entry for a removed ability has to degrade
            // to "this bee produces nothing" instead of taking down the tick.
            if (ability == null) {
                continue;
            }
            if (ability.getType() != type && ability.getType() != AbilityType.OTHER) {
                continue;
            }
            if (!beeGifted && slot.gifted()) {
                continue;
            }
            weights.put(ability, slot.getProbability());
            eligible++;
        }

        if (eligible == 0) {
            return null;
        }
        // ProbabilityMap's `if (probability > 0)` filter, and the class comment says why it has to
        // be here rather than inside the picker.
        Map<AbstractAbility, Double> drawable = new LinkedHashMap<>();
        for (Map.Entry<AbstractAbility, Double> weight : weights.entrySet()) {
            if (weight.getValue() > 0) {
                drawable.put(weight.getKey(), weight.getValue());
            }
        }
        // `drawable.isEmpty()` is the monolith's inherited defect, still caught here: a bee whose
        // every eligible ability has probability 0 must decline rather than throw out of the tick.
        if (drawable.isEmpty()) {
            return null;
        }
        return new WeightedRandomPicker<>(drawable).pick();
    }
}