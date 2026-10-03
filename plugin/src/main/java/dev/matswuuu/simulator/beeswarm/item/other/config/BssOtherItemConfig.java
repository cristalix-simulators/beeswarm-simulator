package dev.matswuuu.simulator.beeswarm.item.other.config;

import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItem;
import dev.matswuuu.simulator.beeswarm.item.other.BssOtherItemDefinition;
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
 * The registered {@code simulator.beeswarm.item.base.other} config. One of the two config beans the
 * {@code other} family registers, and the sibling of
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.config.BssTreatConfig} on the third
 * {@code item.base.} prefix.
 *
 * <p>The prefix is the one {@code tools/migrate-configs} derives from the monolith's key path. The
 * tool's own {@code document_keys} docstring names this file as the example of a file whose key path is
 * not its directory: {@code beeswarm/item/inventory.yml} sits at {@code item.base.other}, because
 * {@code item} → {@code base} → {@code other} is the deepest single-child chain in it. So the target is
 * {@code simulator.beeswarm.item.base.other} and not {@code ...item.inventory} — the same rule the egg,
 * treat and jelly prefixes follow, and the same reason a shorter prefix would be a claim the tool's
 * table does not back.
 *
 * <p>It holds {@link BssOtherItemDefinition}s, not {@link BssOtherItem}s — the platform's split, so a
 * live item never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <h2>The array is called {@code items}, and the monolith's key was structural</h2>
 *
 * <p>{@code item.base.other.list → ...other.items}: the monolith's {@code ItemConfiguration} walked the
 * merged tree until it hit the first {@code list} array, so {@code list} was a name that said nothing,
 * and {@code BssEggConfig} names its array {@code eggs} and {@code BssTreatConfig} its {@code treats}
 * for exactly this reason.
 *
 * <p>Not {@code Set}ed, like {@code BssItemConfig} and {@code BssSpecialItemConfig}: declaration order
 * is what a future menu would list them in, and {@code ConfigResourcesTest} has already been bitten by
 * a config family whose ordering claim was not checked.
 *
 * <p><b>{@link #getItemsByName()} is a method and not a property</b>, for
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldConfig#getFieldsByName()}'s reason: a getter that
 * reshaped {@link #items} would make {@code otherItem.yml}'s array bind into something the bean never
 * stored.
 *
 * <h2>Duplicate names are a startup failure, caught twice over</h2>
 *
 * <p>Once here by name, and once by {@code GameObjectService.cacheConfig}'s
 * {@code "Duplicate definitions name: "} — because {@code allDefinitions} is keyed by name across every
 * registered {@code GameObjectConfig}, so one game's item must not shadow another's, and an
 * {@code other} item cannot collide with a treat, a jelly or an egg either: they arrive through four
 * separate {@code registerConfig} calls into the same global map.
 */
@Data
public class BssOtherItemConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull BssOtherItemDefinition> items = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return items;
    }

    /**
     * The {@code other} items by name, in declaration order.
     *
     * @throws IllegalStateException if two share a name, which would make one of them unreachable
     *                               through {@code GameObjectService.create}
     */
    public Map<String, BssOtherItemDefinition> getItemsByName() {
        Map<String, BssOtherItemDefinition> byName = new LinkedHashMap<>();
        for (BssOtherItemDefinition definition : items) {
            BssOtherItemDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two other items in simulator.beeswarm.item.base.other are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
