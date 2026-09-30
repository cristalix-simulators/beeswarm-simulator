package dev.matswuuu.simulator.beeswarm.item.config;

import dev.matswuuu.simulator.beeswarm.item.ArmorDefinition;
import dev.matswuuu.simulator.beeswarm.item.EquipmentSlot;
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
 * The registered {@code simulator.beeswarm.item.shopItem.armor} config: all 34 armour pieces, in
 * declaration order. The second config bean the item family registers, and the prefix the
 * migration tool had reserved for {@code beeswarm/item/equipable/armor/*.yml} — minus the
 * {@code bag} that was never this family's name, which is the whole of the collision
 * {@code configs/armor.yml} documents.
 *
 * <p>It holds {@link ArmorDefinition}s, not {@code BssArmor}s — the platform's split, so a live
 * piece never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <p><b>It is a separate bean from {@link BssItemConfig} rather than a second list on it</b>,
 * because the platform binds one class at one prefix: {@code ConfigurationService.registerConfig}
 * takes a {@code (class, prefix)} pair, so a bean holding both the tools and the armour would
 * have to be registered at {@code ...shopItem.tool} and could not also see
 * {@code ...shopItem.armor}. Two beans, two prefixes, two {@code gameObjectService.registerConfig}
 * calls — and {@code GameObjectService} merges every registered config's definitions into one
 * global name map, so a hat and a net cannot collide on a name either.
 *
 * <p>Not {@code Set}ed, for {@link BssItemConfig}'s reason: the monolith's order is the shop
 * order, and a {@code Set} of definitions with no ordering guarantee inside it would throw that
 * away for no benefit. Duplicate names are a startup failure, caught twice over — by
 * {@link #getArmorsByName()} for this file and by {@code GameObjectService.cacheConfig}'s
 * {@code "Duplicate definitions name: "} for the global registry.
 */
@Data
public class BssArmorConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull ArmorDefinition> armors = Collections.emptyList();

    /**
     * {@inheritDoc}
     *
     * <p><b>And it validates each piece's slot, which is the reason this method throws at
     * all.</b> {@link ArmorDefinition#slot} is an {@link EquipmentSlot}, so Jackson has already
     * refused {@code HEAD} or {@code hat} — a binding failure, at {@code reload()}, before this
     * is ever called. What survives binding is a legal constant that is still the wrong one:
     * {@code slot: TOOL} on a hat parses, and would put a mask in the tool slot, where it
     * competes with the net for one entry of the equipment map and
     * {@code BssEquipment.equip} would happily put it there. Naming it here turns that into a
     * boot failure with a message that says which entry is wrong.
     *
     * <p>{@link EquipmentSlot#isArmor()} rather than a local list of the four, so the answer has
     * one source of truth: adding a slot constant to the enum makes that exhaustive switch fail
     * to compile until someone says whether the new slot is an armour slot.
     */
    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        for (ArmorDefinition definition : armors) {
            EquipmentSlot slot = definition.getSlot();
            if (slot != null && !slot.isArmor()) {
                throw new IllegalStateException(
                        "Armour '" + definition.getName() + "' in simulator.beeswarm.item.shopItem"
                                + ".armor declares slot " + slot + ", which is not an armour slot. "
                                + "An equipment slot is where a piece is WORN, and the tool slot "
                                + "belongs to BssTool alone.");
            }
        }
        return armors;
    }

    /**
     * The armour by name, in declaration order. A method rather than a second property, for
     * {@link BssItemConfig#getToolsByName()}'s reason: a getter that reshaped {@link #armors}
     * would make {@code armor.yml}'s array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two pieces share a name, which would silently drop one
     */
    public Map<String, ArmorDefinition> getArmorsByName() {
        Map<String, ArmorDefinition> byName = new LinkedHashMap<>();
        for (ArmorDefinition definition : armors) {
            ArmorDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two armour pieces in simulator.beeswarm.item.shopItem.armor are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
