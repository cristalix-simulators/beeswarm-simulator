package dev.matswuuu.simulator.beeswarm.item.special.config;

import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem;
import dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItemDefinition;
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
 * The {@code simulator.beeswarm.item.special} config: all five special items, in declaration order.
 * One of the two config beans the special family registers, and the one prefix the migration tool
 * had already reserved for the family.
 *
 * <h2>One prefix for five files, and the difference from the armour and amulet</h2>
 *
 * <p>{@code tools/migrate-configs} reserved five separate prefixes —
 * {@code simulator.beeswarm.item.special.gumdrops}, {@code .jellyBeans}, {@code .microConverter},
 * {@code .magicBean}, {@code .nightBell} — one per monolith file, because the tool derives a target
 * from a key path and each of the five files sat on its own. The armour slice and the amulet slice
 * each had to collapse theirs because those files <b>collided</b> on one key; these five do not
 * collide, and they are collapsed anyway, for the platform's reason rather than the monolith's:
 * {@code ConfigurationService.registerConfig} binds one class at one prefix, so five prefixes means
 * five beans, five suppliers, five factories, five document classes and five {@code NamedType}s
 * for a family whose five members differ only in what a use handler does with them.
 * {@code GameObjectService.registerConfig} takes a single {@code ConfigSupplier} and
 * {@code getFactory} resolves one factory by the definition's class, so there is nowhere to put five
 * without five of everything.
 *
 * <p>The five <b>names</b> survive untouched inside one {@code items} array, and they are what the
 * shop, the donate menu and every payload address. See {@link dev.matswuuu.simulator.beeswarm.
 * item.special.BssSpecialKind} for why the five {@code TYPE_MAP} keys do not survive as five
 * sections.
 *
 * <p>It holds {@link BssSpecialItemDefinition}s, not {@link BssSpecialItem}s — the platform's split,
 * so a live item never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <h2>Not {@code Set}ed, and the reason the tool's other family was</h2>
 *
 * <p>{@code BoosterItemConfig} holds a {@code Set}, because the order of twelve purchased boosters
 * is not a thing anything renders. Here the order <em>is</em>: five items, and the order a future
 * item menu lists them in is the order this file declares. A {@code Set} would throw that away for
 * no benefit, and {@code ConfigResourcesTest} has already been bitten by a config family whose
 * ordering claim was not checked.
 *
 * <h2>Duplicate names are a startup failure, caught twice</h2>
 *
 * <p>Once here by {@link #getSpecialItemsByName()}, and once by
 * {@code GameObjectService.cacheConfig}'s {@code "Duplicate definitions name: "} — because
 * {@code allDefinitions} is keyed by name across every registered {@code GameObjectConfig} and one
 * game's item must not shadow another's. Five names that collide would make a shop entry silently
 * buy the wrong item, so both are worth having.
 */
@Data
public class BssSpecialItemConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull BssSpecialItemDefinition> items = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return items;
    }

    /**
     * The special items by name, in declaration order. {@code FieldConfig.getFieldsByName()} is the
     * pattern this copies, and for the same reason: it is a method, not a second property, because a
     * getter that reshaped {@link #items} would make the file's array bind into something the bean
     * never stored.
     *
     * @throws IllegalStateException if two entries share a name, which would silently drop one
     */
    public Map<String, BssSpecialItemDefinition> getSpecialItemsByName() {
        Map<String, BssSpecialItemDefinition> byName = new LinkedHashMap<>();
        for (BssSpecialItemDefinition definition : items) {
            BssSpecialItemDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two special items in simulator.beeswarm.item.special are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
