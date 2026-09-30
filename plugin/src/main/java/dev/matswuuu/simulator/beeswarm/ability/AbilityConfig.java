package dev.matswuuu.simulator.beeswarm.ability;

import java.util.List;

/**
 * What every one of the eighteen per-kind config beans satisfies, and the only thing
 * {@link AbilityService} needs in order to read them all.
 *
 * <h2>Eighteen beans and eighteen prefixes, and why not one</h2>
 *
 * <p>{@code ConfigurationService.registerConfig} takes a {@code (class, prefix)} pair, so a prefix
 * binds exactly one shape. The eighteen abilities have eighteen genuinely different shapes —
 * {@link ability.beamstorm.BeamStorm} is {@code (int, int)}, {@link ability.goo.Glob} is
 * {@code (int)}, {@link ability.bearmorph.BearMorphAbility} is {@code (String, Map<String, Stat>)}
 * and {@link ability.easterbunny.EasterBunnyAbility} is a list of bunny records — so one bean would
 * have had to carry every field of every ability as optional, and {@code radius} would have been a
 * legal field on a {@code glob}, a {@code gumdrop-barrage} <em>and</em> a {@code shooting-spike}
 * with nothing able to say which it was.
 *
 * <p>The alternative — one bean holding a polymorphic {@code List<AbstractAbility>} — needs
 * {@code @JsonTypeInfo} and {@code @JsonSubTypes}, which live in
 * {@code com.fasterxml.jackson.annotation} even in Jackson 3. {@code AGENTS.md} forbids that
 * package, the {@code :plugin} shadow jar relocates it, and {@code ru.cristalix.core:bukkit-api}
 * may not go on the test classpath precisely because it bundles a pre-2.12 copy of those
 * annotations. So: one prefix per kind, one bean per kind, and a shape that cannot be wrong.
 *
 * <h2>The prefixes, and what they resolve</h2>
 *
 * <p>{@code tools/migrate-configs} had already reserved
 * {@code simulator.beeswarm.ability.<name>} for thirteen of the sixteen monolith files, and one
 * bare {@code simulator.beeswarm.ability} for the other three — {@code bearMorph.yml},
 * {@code bomb.yml} and {@code boost.yml} plus {@code vicious.yml}, four files that all declared
 * the bare {@code hive.bee.abilities}. That is the monolith's own key collision, and this slice
 * resolves it the way {@link dev.matswuuu.simulator.beeswarm.item.config.BssArmorConfig} resolved
 * {@code item.shopItem.armor.bag.list}: by splitting. {@link #kind()} is the last segment of the
 * prefix it is registered at, and {@code ConfigResourcesTest} reads the prefixes back out of
 * {@link dev.matswuuu.simulator.beeswarm.config.BeeSwarmConfigModule}, so the two can be compared.
 *
 * @see AbstractAbility for what an ability is
 */
public interface AbilityConfig {

    /**
     * The kind, which is the last segment of the prefix this bean is registered at. Not a
     * per-class constant: the prefix is already the kind, and a second copy of the same string
     * would be a second thing that could drift.
     */
    String kind();

    /**
     * This kind's abilities, in declaration order.
     *
     * <p>A {@code List} and not a {@code Set}: the order is the {@code ability.yml} order, and a
     * set would throw it away for nothing — the same reason {@code BssAmuletConfig} is not a
     * {@code Set}. Nothing indexes by position (unlike a bee's hive slot), but the order is what
     * a reader of the file expects and what makes an error message point somewhere useful.
     */
    List<? extends AbstractAbility> getAbilities();
}