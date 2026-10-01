package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The {@code simulator.beeswarm.bee} config: all thirty-seven bee types of the monolith's
 * {@code beeswarm/bee/beeType.yml}, in its own order.
 *
 * <p>The prefix is the one {@code tools/migrate-configs} had already derived for that file, and it is
 * shared with a second monolith file — {@code beeswarm/bee/bee.yml}, holding {@code egg-returnable},
 * {@code treat-giftable}, {@code favourite-food}, {@code treat-gift-amount} and
 * {@code favourite-treat-multiplier} — because the tool's {@code document_keys} walks the deepest
 * single-child chain of a document's top-level key and <em>both</em> files collapse onto
 * {@code beeswarm.bee}.
 *
 * <p><b>One of the other file's five keys has since been carried, at a prefix of its own.</b>
 * {@code favourite-treat-multiplier} is read by
 * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreatFeedService} and lives in
 * {@code configs/bee.yml}'s {@code feed:} block, bound by
 * {@link dev.matswuuu.simulator.beeswarm.bee.config.BssBeeFeedConfig} at
 * {@code simulator.beeswarm.bee.feed} — because this bean already binds here and
 * {@code ConfigurationService} binds one class at one prefix. The other four are a feeding-and-gifting
 * wave's problem and each has a stated reason; see {@code configs/bee.yml}'s header, which
 * documents all five and names {@code favourite-food}'s as DEAD in the monolith.
 *
 * <h2>Why it is not a {@code GameObjectConfig}</h2>
 *
 * <p>Every other game prefix this project registers is a {@code GameObjectConfig}, and every one of
 * them is an <em>item</em>: the tool, the armour, the amulet, the five special items. A bee type is
 * not an item. Nothing grants one, nothing buys one, it has no texture, display name or description,
 * and there is no factory to build one because there is no instance of it to build — a bee type is a
 * row of numbers, and the thing it configures is a {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry}
 * holding a string. {@link dev.matswuuu.simulator.beeswarm.badge.BssBadgeConfig} is the sibling shape.
 *
 * <h2>The three lookups, and why they are methods</h2>
 *
 * <p>{@link #getBeeTypesByName()}, {@link #getBeeTypesByRarity(BssBeeRarity)} and
 * {@link #requireByName(String)} are all methods rather than second properties, following
 * {@code FieldConfig.getFieldsByName()} and {@code BssItemConfig.getToolsByName()}: a getter that
 * reshaped {@link #beeTypes} would make {@code bee.yml}'s array bind into something the bean never
 * stored.
 *
 * <p><b>Order is {@link BssBeeRarity} order, and that is load-bearing for a roll.</b> The monolith's
 * {@code BeeService.getBeeTypes()} was {@code beeTypes.sort(Comparator.comparing(BeeType::getRarity))},
 * so the list a rarity filter produces is ordered by the enum rather than by the file. Nothing reads
 * the order today — {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService} picks one
 * uniformly at random — and it is kept anyway so that a future weighted roll has the monolith's
 * ordering to inherit rather than the file's.
 */
@Data
public class BssBeeTypeConfig {

    @NotEmpty
    private List<@Valid @NotNull BssBeeType> beeTypes = Collections.emptyList();

    /**
     * Every bee type by name, in declaration order.
     *
     * @throws IllegalStateException if two types share a name, which would make one of them
     *                               unreachable through {@link #requireByName(String)} and would give
     *                               {@code BeeEntry.type} two possible answers
     */
    public Map<String, BssBeeType> getBeeTypesByName() {
        Map<String, BssBeeType> byName = new LinkedHashMap<>();
        for (BssBeeType beeType : beeTypes) {
            BssBeeType previous = byName.put(beeType.getName(), beeType);
            if (previous != null) {
                throw new IllegalStateException("Two bee types in simulator.beeswarm.bee are named '"
                        + beeType.getName() + "'");
            }
        }
        return Collections.unmodifiableMap(byName);
    }

    /**
     * The bee types of one rarity, in {@link BssBeeRarity} order — the monolith's
     * {@code BeeService.getBeeTypes()} sort, which {@code EggManager.getRandomBeeType} then filtered.
     *
     * <p>Empty rather than an error for a rarity no type carries, because {@link BssBeeRarity#UNCOMMON}
     * legitimately carries none. The caller is what refuses: see
     * {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggHatchService}, which logs and declines
     * rather than throwing out of an empty {@code RandomUtil.getRandomElement} — which is what the
     * monolith's own {@code getRandomElement} would have done.
     */
    public List<BssBeeType> getBeeTypesByRarity(BssBeeRarity rarity) {
        if (rarity == null) {
            return List.of();
        }
        List<BssBeeType> matching = new ArrayList<>();
        for (BssBeeType beeType : beeTypes) {
            if (beeType.getRarity() == rarity) {
                matching.add(beeType);
            }
        }
        return List.copyOf(matching);
    }

    /** Every rarity that at least one shipped bee type carries, in enum order. */
    public Map<BssBeeRarity, List<BssBeeType>> getBeeTypesByRarity() {
        Map<BssBeeRarity, List<BssBeeType>> byRarity = new EnumMap<>(BssBeeRarity.class);
        for (BssBeeRarity rarity : BssBeeRarity.values()) {
            byRarity.put(rarity, getBeeTypesByRarity(rarity));
        }
        return Collections.unmodifiableMap(byRarity);
    }

    /**
     * The bee type a {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry} names.
     *
     * @throws IllegalStateException if no type carries that name — which is what a
     *                               {@code BeeEntry} written by a build whose {@code bee.yml} has
     *                               since lost the species looks like, and is a defect worth naming
     *                               rather than a silent zero payout
     */
    public BssBeeType requireByName(String name) {
        BssBeeType beeType = getBeeTypesByName().get(name);
        if (beeType == null) {
            throw new IllegalStateException("No bee type named '" + name
                    + "' in simulator.beeswarm.bee. A player's saved bee references it, or an egg "
                    + "names it, and neither can be produced from anything else.");
        }
        return beeType;
    }

}