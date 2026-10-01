package dev.matswuuu.simulator.beeswarm.item.treat.config;

import dev.matswuuu.simulator.beeswarm.item.treat.BssTreat;
import dev.matswuuu.simulator.beeswarm.item.treat.TreatDefinition;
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
 * The registered {@code simulator.beeswarm.item.base.treat} config: all nine treats, in declaration
 * order. One of the two config beans the treat family registers, and the first at {@code ...item.base.}
 * that is not an egg.
 *
 * <p>The prefix is the one {@code tools/migrate-configs} had already reserved for the monolith's
 * {@code item.base.treat}, used verbatim — the same string the egg family uses for
 * {@code item.base.egg}, and for the same reason: the monolith's key path was {@code item.base.treat},
 * so the target derives from the key rather than from the folder, and a shorter prefix would be a
 * claim the tool's own table does not back.
 *
 * <p>It holds {@link TreatDefinition}s, not {@link BssTreat}s — the platform's split, so a live treat
 * never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <p>Not {@code Set}ed, like {@link dev.matswuuu.simulator.beeswarm.item.config.BssItemConfig} and
 * {@link dev.matswuuu.simulator.beeswarm.item.special.config.BssSpecialItemConfig}: the declaration
 * order is what a future treat menu lists them in, and a {@code Set} would throw that away for no
 * benefit. {@code ConfigResourcesTest} has already been bitten by a config family whose ordering
 * claim was not checked.
 *
 * <p>Duplicate <em>names</em> are a startup failure, caught twice over — by
 * {@link #getTreatsByName()} here for the config, and by
 * {@code GameObjectService.cacheConfig}'s {@code "Duplicate definitions name: "} for the registry,
 * because {@code allDefinitions} is keyed by name across every registered {@code GameObjectConfig} and
 * one game's treat must not shadow another's item. So a treat cannot collide with a jelly either: they
 * arrive through two {@code registerConfig} calls into the same global map.
 */
@Data
public class BssTreatConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull TreatDefinition> treats = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return treats;
    }

    /**
     * The treats by name, in declaration order. {@link dev.matswuuu.simulator.beeswarm.field.FieldConfig
     * .getFieldsByName()} is the pattern this copies, and for the same reason: it is a method, not a
     * second property, because a getter that reshaped {@link #treats} would make {@code treat.yml}'s
     * array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two treats share a name, which would silently drop one
     */
    public Map<String, TreatDefinition> getTreatsByName() {
        Map<String, TreatDefinition> byName = new LinkedHashMap<>();
        for (TreatDefinition definition : treats) {
            TreatDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two treats in simulator.beeswarm.item.base.treat are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}