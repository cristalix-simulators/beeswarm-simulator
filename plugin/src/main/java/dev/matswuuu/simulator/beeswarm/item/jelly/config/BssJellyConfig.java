package dev.matswuuu.simulator.beeswarm.item.jelly.config;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.item.jelly.BssJelly;
import dev.matswuuu.simulator.beeswarm.item.jelly.JellyDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.item.base.jelly} config: both jellies, in declaration order.
 * One of the two config beans the jelly family registers, and the sibling of
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.config.BssTreatConfig} on the prefix the migration
 * tool had already reserved for the monolith's {@code item.base.jelly}.
 *
 * <p>Two prefixes rather than one for both {@code item.base} families, and the same reason the egg
 * slice used two: {@code ConfigurationService.registerConfig} binds one class at one prefix, so a
 * bean holding both the treats and the jellies could only be registered at one of the two paths and
 * could not see the other. And they are different beans anyway — {@link BssTreatConfig}'s array is a
 * list of definitions and this one's carries a map and a set apiece.
 *
 * <p>It holds {@link JellyDefinition}s, not {@link BssJelly}s — the platform's split, so a live jelly
 * never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <h2>{@link #getJelliesByName()} throws on a shared chance, and that is the one whole-file
 * invariant</h2>
 *
 * <p>Nothing on a single {@link JellyDefinition} can see that two of <em>its own</em> rarities are
 * priced the same, and the monolith's {@code getChances()} — a {@code TreeMap} keyed by the chance
 * value — turned that into a silent loss: two equal keys, the second {@code put} replaces the first,
 * and one rarity leaves the ladder with no error anywhere. {@link BssJelly#chanceLadder()} refuses at
 * runtime as well, so nothing is ever lost silently; this is the half that fails <b>at boot, naming
 * both rarities</b>, which is the difference between a config defect and a balance bug discovered by a
 * player.
 *
 * <p>It is here rather than in {@link #getDefinitions()} because {@code GameObjectService.cacheConfig}
 * calls {@code getDefinitions()} on every reload and a throw from there is a boot failure — which is
 * what is wanted — but the message this one produces is the actionable one.
 *
 * <h2>Duplicate names are a startup failure, caught twice</h2>
 *
 * <p>Once here by name, and once by {@code GameObjectService.cacheConfig}'s
 * {@code "Duplicate definitions name: "} — because {@code allDefinitions} is keyed by name across every
 * registered {@code GameObjectConfig}, so one game's jelly must not shadow another's item and a jelly
 * cannot collide with a treat either: they arrive through two {@code registerConfig} calls into the
 * same global map.
 */
@Data
public class BssJellyConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull JellyDefinition> jellies = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return jellies;
    }

    /**
     * The jellies by name, in declaration order, each checked for a shared chance.
     *
     * @throws IllegalStateException if two jellies share a name — which would make one of them
     *                               unreachable through {@code GameObjectService.create} — or if one
     *                               jelly prices two rarities the same, which is the monolith's silent
     *                               ladder loss. The message names the jelly and <b>both</b> rarities,
     *                               because "your chances are wrong" is not something an operator can
     *                               act on
     */
    public Map<String, JellyDefinition> getJelliesByName() {
        Map<String, JellyDefinition> byName = new LinkedHashMap<>();
        for (JellyDefinition definition : jellies) {
            JellyDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException("Two jellies in simulator.beeswarm.item.base.jelly "
                        + "are named '" + definition.getName() + "'");
            }
            rejectSharedChance(definition);
        }
        return Collections.unmodifiableMap(byName);
    }

    /**
     * Refuses a jelly that prices two rarities the same.
     *
     * <p>A private method rather than an inline loop so that the reason lives next to the message and
     * not inside a collection expression, and so {@link BssJelly#chanceLadder()}'s own runtime
     * refusal can point at this one by name in its message.
     */
    private static void rejectSharedChance(JellyDefinition definition) {
        Map<Double, BssBeeRarity> priced = new HashMap<>();
        definition.getChances().forEach((rarity, chance) -> {
            BssBeeRarity clash = priced.put(chance, rarity);
            if (clash != null) {
                throw new IllegalStateException("The jelly '" + definition.getName() + "' in "
                        + "simulator.beeswarm.item.base.jelly prices " + clash + " and " + rarity
                        + " at the same chance of " + chance + ". The ladder this jelly is walked along"
                        + " is ordered by chance value, so one of the two would silently disappear"
                        + " from it - give them different prices.");
            }
        });
    }

}