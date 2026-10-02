package dev.matswuuu.simulator.beeswarm.item.sprinkler.config;

import dev.matswuuu.simulator.beeswarm.item.sprinkler.SprinklerDefinition;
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
 * The registered {@code simulator.beeswarm.item.shopItem.sprinkler} config: the five sprinklers, in
 * declaration order. The fourth of the four {@code shopItem} config beans, and the reason it is a
 * fourth bean rather than a second list in {@code BssItemConfig} is that bean's: the platform binds
 * one class at one prefix, so a bean holding the tools, the armour, the amulets <em>and</em> the
 * sprinklers could only be registered at one of the four paths and could not see the other three.
 *
 * <p>Holds {@link SprinklerDefinition}s rather than {@code BssSprinkler}s — the platform's split,
 * so a live sprinkler never aliases a shared config bean. {@link #getDefinitions()} is the whole
 * of the {@link GameObjectConfig} contract.
 *
 * <p>Not {@code Set}ed, and not {@link dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig}'s
 * ordering argument either: the monolith's list order was the shop order and the tier order, and a
 * {@code Set} would throw both away. Duplicate <em>names</em> are a startup failure, caught twice
 * over — {@link #getSprinklersByName()} here and {@code GameObjectService.cacheConfig}'s {@code
 * "Duplicate definitions name: "} for the registry, since {@code allDefinitions} is keyed by name
 * across every registered {@code GameObjectConfig} and a tool must not be able to shadow a
 * sprinkler.
 */
@Data
public class BssSprinklerConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull SprinklerDefinition> sprinklers = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return sprinklers;
    }

    /**
     * The sprinklers by name, in declaration order — {@code FieldConfig.getFieldsByName()} and
     * {@code BssItemConfig.getToolsByName()} are the same method for the same reason: it is a
     * method, not a second property, because a getter that reshaped {@link #sprinklers} would make
     * {@code sprinkler.yml}'s array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two sprinklers share a name, which would silently drop one
     */
    public Map<String, SprinklerDefinition> getSprinklersByName() {
        Map<String, SprinklerDefinition> byName = new LinkedHashMap<>();
        for (SprinklerDefinition definition : sprinklers) {
            SprinklerDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two sprinklers in simulator.beeswarm.item.shopItem.sprinkler are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}