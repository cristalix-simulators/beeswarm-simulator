package dev.matswuuu.simulator.beeswarm.item.egg.config;

import dev.matswuuu.simulator.beeswarm.item.egg.BssEggDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.item.base.egg} config: the four eggs {@code egg.yml} declares.
 *
 * <p>All four, verbatim in name and rarity. The prefix is the one {@code tools/migrate-configs} had
 * already reserved for {@code beeswarm/item/egg.yml}, whose key path is {@code item.base.egg} —
 * structural rather than a name, because the monolith's {@code ItemConfiguration} walked the merged
 * tree until it hit the first {@code list} array.
 *
 * <h2>Why the certain eggs are a SECOND {@code GameObjectConfig} and not a second list here</h2>
 *
 * <p>The monolith's thirty-seven certain eggs existed in no file: {@code CertainEggConfiguration} was
 * an {@code ItemProvider} that ran once at config time and put an entry per bee type into the item
 * registry. Reproducing them as a static list would be the migration's usual sin — a second place for
 * the same fact to live — because a new bee type in {@code configs/bee.yml} would then need a hand
 * written egg here as well, and nothing would say so.
 *
 * <p>So they are computed, in {@link BssCertainEggConfig}, from the bee-type config this project
 * already binds. That is the platform's own extension point for a generated catalogue: {@code
 * GameObjectService.registerConfig} takes any {@code ConfigSupplier} and {@code getDefinitions()} is
 * an ordinary method, and {@code registerConfig} re-caches it on every reload — so a {@code /sim
 * reload} that adds a bee type adds its certain egg in the same pass.
 *
 * <p>Two registrations, both keyed into one namespace: {@code GameObjectService.allDefinitions} is a
 * single map keyed by name across every registered {@code GameObjectConfig}, so the four names here and
 * the thirty-seven generated names have to not collide — and they cannot, because the generated ones
 * all carry {@link BssEggDefinition#CERTAIN_EGG_PREFIX} and none of the four is prefixed.
 *
 * <p>It is <b>not</b> {@code Set}ed, for {@code BssSpecialItemConfig}'s reason: the order an egg
 * menu lists in is the order this file declares, and four entries with no stable order is a menu that
 * reshuffles between boots.
 */
@Data
public class BssEggConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull BssEggDefinition> eggs = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return eggs;
    }

    /**
     * The declared eggs by name, in declaration order. {@code BssSpecialItemConfig.getSpecialItemsByName()}
     * is the pattern this copies: a method, not a second property, because a getter that reshaped
     * {@link #eggs} would make {@code egg.yml}'s array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two entries share a name, which would silently drop one
     */
    public Map<String, BssEggDefinition> getEggsByName() {
        Map<String, BssEggDefinition> byName = new LinkedHashMap<>();
        for (BssEggDefinition definition : eggs) {
            BssEggDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two eggs in simulator.beeswarm.item.base.egg are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}