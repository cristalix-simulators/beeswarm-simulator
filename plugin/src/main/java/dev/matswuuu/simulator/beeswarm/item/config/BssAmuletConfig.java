package dev.matswuuu.simulator.beeswarm.item.config;

import dev.matswuuu.simulator.beeswarm.item.AmuletBuff;
import dev.matswuuu.simulator.beeswarm.item.AmuletDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.stat.range.StatRange;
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
 * The registered {@code simulator.beeswarm.item.shopItem.amulet} config: all 17 amulets, in
 * declaration order — ant, shell and star by tier, then moon and king-beetle. The third config bean
 * the item family registers, and the prefix that resolves the five-file collision the monolith had
 * at {@code beeswarm.amulet.amulets}; {@code configs/amulet.yml} argues why it is one prefix and not
 * five.
 *
 * <p>It holds {@link AmuletDefinition}s, not {@code BssAmulet}s — the platform's split, so a live
 * amulet never aliases a shared config bean. {@link #getDefinitions()} is the whole of the
 * {@link GameObjectConfig} contract and there is no second source of definitions.
 *
 * <p><b>It is a separate bean from {@link BssItemConfig} and {@link BssArmorConfig} rather than a
 * third list on either</b>, because the platform binds one class at one prefix:
 * {@code ConfigurationService.registerConfig} takes a {@code (class, prefix)} pair, so a bean holding
 * the tools, the armour and the amulets would have to be registered at one of the three paths and
 * could not see the other two. Three beans, three prefixes, three
 * {@code gameObjectService.registerConfig} calls — and {@code GameObjectService} merges every
 * registered config's definitions into one global name map, so a net, a mask and an amulet cannot
 * collide on a name either.
 *
 * <p>Not {@code Set}ed, for {@link BssItemConfig}'s reason: the monolith's order is the shop order,
 * and a {@code Set} of definitions with no ordering guarantee inside it would throw that away for no
 * benefit. Duplicate names are a startup failure, caught twice over — by
 * {@link #getAmuletsByName()} for this file and by {@code GameObjectService.cacheConfig}'s
 * {@code "Duplicate definitions name: "} for the global registry.
 */
@Data
public class BssAmuletConfig implements GameObjectConfig {

    @NotEmpty
    private List<@Valid @NotNull AmuletDefinition> amulets = Collections.emptyList();

    /**
     * {@inheritDoc}
     *
     * <p><b>And it validates each entry's roll inputs, which is the reason this method throws at
     * all.</b> {@code BssArmorConfig.getDefinitions()} had one thing to check — that an armour did
     * not declare the tool slot — because armour's slot is data. An amulet's slot is the
     * {@link dev.matswuuu.simulator.beeswarm.item.EquipmentSlot#AMULET} constant, so there is
     * nothing there to get wrong, and the checks that remain are the two that {@code normalize}
     * cannot make and that the roll cannot survive:
     *
     * <ul>
     *   <li><b>A buff range with no name, or with no value.</b> {@code StatRange.name} and
     *       {@code StatRange.value} are not annotated in simulator-core — {@code value} has no
     *       field initialiser at all, so a range bound without a {@code value:} block holds
     *       {@code null}. Either way the file binds with no complaint: a nameless range would build
     *       a stat nobody can read, {@code enrich} would log
     *       {@code "No stat found for name: null"}, and {@code getStatValue} on it would throw
     *       {@code IllegalStateException: Stat 'null' is not registered} on whichever player first
     *       wore it; a valueless one throws {@code NullPointerException} inside
     *       {@code DoubleRange.random()} the moment the roll reaches it.</li>
     *   <li><b>A {@code buffsAmount} the roll cannot take.</b> The roll takes
     *       {@code subList(0, count)} over the buff list, so a count above the list size is an
     *       {@link IndexOutOfBoundsException} at generation time, and a count of zero or less rolls
     *       nothing at all and leaves an amulet that grants only its guaranteed buffs with no way to
     *       say so. {@code buffsAmount: 0} is <em>not</em> that case — it is the monolith's
     *       "absent", which {@link AmuletDefinition#getBuffsAmount()} turns into
     *       {@code ceil(size / 2)} — so only a negative value and an over-large one are rejected.</li>
     * </ul>
     *
     * <p>Both are boot failures with a message naming the entry, rather than a first-player
     * failure discovered by a player. Neither is checkable by the compiler, and {@code @NotEmpty}
     * sees a list of non-null entries either way.
     */
    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        for (AmuletDefinition definition : amulets) {
            List<AmuletBuff> buffs = definition.getBuffs();
            if (buffs == null || buffs.isEmpty()) {
                // @NotEmpty already covers this; reached only by a hand-built config, and the
                // roll would divide by the size, so it is named rather than NPE'd on.
                throw new IllegalStateException("Amulet '" + definition.getName()
                        + "' in simulator.beeswarm.item.shopItem.amulet declares no buffs");
            }
            for (AmuletBuff buff : buffs) {
                StatRange<?> range = buff == null ? null : buff.getRange();
                String name = range == null ? null : range.getName();
                if (name == null || name.isBlank()) {
                    throw new IllegalStateException("Amulet '" + definition.getName()
                            + "' in simulator.beeswarm.item.shopItem.amulet has a buff range with no "
                            + "stat name. The roll builds a Stat from it and nothing can read it: "
                            + "Stat.getStatValue throws for an unregistered name, and enrich logs "
                            + "\"No stat found for name: null\".");
                }
                if (range.getValue() == null) {
                    throw new IllegalStateException("Amulet '" + definition.getName()
                            + "' in simulator.beeswarm.item.shopItem.amulet rolls '" + name
                            + "' with no value: min and max. StatRange carries no field initialiser "
                            + "for its DoubleRange, so a range with no `value:` block binds to null "
                            + "and the roll throws from DoubleRange.random() on the first drop.");
                }
            }
            int amount = definition.getBuffsAmount();
            if (amount < 1 || amount > buffs.size()) {
                throw new IllegalStateException("Amulet '" + definition.getName()
                        + "' in simulator.beeswarm.item.shopItem.amulet rolls " + amount
                        + " of its " + buffs.size() + " buffs. It must be between 1 and the number of "
                        + "buffs; omit it entirely for the default of ceil(buffs / 2).");
            }
        }
        return amulets;
    }

    /**
     * The amulets by name, in declaration order. A method rather than a second property, for
     * {@link BssItemConfig#getToolsByName()}'s reason: a getter that reshaped {@link #amulets} would
     * make {@code amulet.yml}'s array bind into something the bean never stored.
     *
     * @throws IllegalStateException if two amulets share a name, which would silently drop one
     */
    public Map<String, AmuletDefinition> getAmuletsByName() {
        Map<String, AmuletDefinition> byName = new LinkedHashMap<>();
        for (AmuletDefinition definition : amulets) {
            AmuletDefinition previous = byName.put(definition.getName(), definition);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two amulets in simulator.beeswarm.item.shopItem.amulet are named '"
                                + definition.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

}
