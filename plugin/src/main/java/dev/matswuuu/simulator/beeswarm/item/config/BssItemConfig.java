package dev.matswuuu.simulator.beeswarm.item.config;

import dev.matswuuu.simulator.beeswarm.item.ToolDefinition;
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
 * The registered {@code simulator.beeswarm.item.shopItem.tool} config: every tool, in declaration
 * order. One of the two config beans the item family registers, and the one prefix the migration
 * tool had already reserved for {@code beeswarm/item/equipable/tool/tool.yml}.
 *
 * <p><b>The armour has its own bean, {@link BssArmorConfig}, and not a second list here.</b> The
 * platform binds one class at one prefix, so a bean holding both the tools and the armour could
 * only be registered at one of the two paths and could not see the other.
 *
 * <p>It holds {@link ToolDefinition}s, not {@code BssTool}s — the platform's split, so a live tool
 * never aliases a shared config bean. {@link #getDefinitions()} is what
 * {@code GameObjectService} reads; it is the whole of the {@link GameObjectConfig} contract and
 * there is no second source of definitions.
 *
 * <p>Not {@code Set}ed, unlike {@code BoosterItemConfig}: the monolith's list order is the shop
 * order, and a {@code Set} of definitions with no ordering guarantee inside it would throw that
 * away for no benefit. Duplicate <em>names</em> are still a startup failure, and they are caught
 * twice over — {@link #getToolsByName()} below for the config, and
 * {@code GameObjectService.cacheConfig}'s {@code "Duplicate definitions name: "} for the registry,
 * because {@code allDefinitions} is keyed by name across every registered {@code GameObjectConfig}
 * and one game's tool must not shadow another's item. A hat and a net therefore cannot collide on
 * a name either: they arrive through two {@code registerConfig} calls into the same global map.
 */
@Data
public class BssItemConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull ToolDefinition> tools = Collections.emptyList();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return tools;
    }

    /**
     * The tools by name, in declaration order. {@code FieldConfig.getFieldsByName()} is the
     * pattern this copies, and for the same reason: it is a method, not a second property, because
     * a getter that reshaped {@link #tools} would make {@code item.yml}'s array bind into
     * something the bean never stored.
     *
     * @throws IllegalStateException if two tools share a name, which would silently drop one
     */
    public Map<String, ToolDefinition> getToolsByName() {
        Map<String, ToolDefinition> byName = new LinkedHashMap<>();
        for (ToolDefinition definition : tools) {
            ToolDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two tools in simulator.beeswarm.item.shopItem.tool are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
