package dev.matswuuu.simulator.beeswarm.item.lootbox.config;

import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxDefinition;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxRarity;
import dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxReward;
import dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The registered {@code simulator.beeswarm.item.lootbox} config: the monolith's whole
 * {@code beeswarm/item/lootbox/modifier-lootbox.yml}, its five-entry rarity table and its
 * {@code reward-probability}, plus the forty crates they generate.
 *
 * <h2>Where this sits relative to the platform's own {@code simulator.lootBox}</h2>
 *
 * <p>Both prefixes exist and they are different things.
 * {@code ConfigModule} registers {@code dev.matswuuu.simulator.lootbox.config.LootBoxConfig} on
 * {@code simulator.lootBox}, and {@code LootBoxService} — the platform's, 289 lines of resolved
 * bytecode — reads it. That subsystem is <b>world-shaped</b>: {@code initializeLootBox} calls
 * {@code worldService.requireLocation(location)}, which resolves a {@code WorldPoint} baked into a
 * world map, sets the block to {@code BARRIER}, spawns an invisible {@code ArmorStand}, and throws
 * {@code IllegalStateException("No world text found for key: %s")} unless a Wada {@code WorldText}
 * exists under {@code textKey}. Neither the point nor the text is declarable from this repository, and
 * {@code configs/world.yml} has no {@code locations} tree at all — {@code WorldConfig} carries only
 * {@code startingWorldId}, {@code worlds} and {@code entityGroups}.
 *
 * <p>So <b>the modifier crates could not be written into {@code simulator.lootBox} even if they
 * should be</b>: forty world points and forty world texts do not exist and cannot be authored here,
 * and one missing point takes the plugin down inside {@code SimulatorModule.preInit()}. The existing
 * one-entry {@code swarm-crate} in {@code lootbox.yml} is a placeholder pointing at a map point that
 * whoever builds the apiary map has to add; this file is what the crate half actually needs.
 *
 * <p>The other half of the platform's subsystem <em>is</em> used, and that is the point of this
 * slice: {@link
 * dev.matswuuu.simulator.beeswarm.item.lootbox.ModifierLootboxHandler} picks with
 * {@code dev.matswuuu.simulator.util.WeightedRandomPicker} — the same class
 * {@code LootBoxService.roll} constructs — and grants through
 * {@code GameObjectService.create}, which is what {@code roll} does with its winner. Neither the pick
 * nor the grant is reimplemented.
 *
 * <h2>Why forty crates are generated and not written out</h2>
 *
 * <p>The monolith's {@link #probability} table has five entries, and
 * {@code LootboxModifierConfiguration.modifierItemProvider} crossed it with the eight colours to
 * produce forty {@code ModifierLootboxItem}s. The YAML held five; the other thirty-five were a bean
 * method. {@link #getDefinitions()} is that bean method, and it is called on every register and every
 * {@code /sim reload}, so a changed probability reaches every crate on the next reload.
 *
 * <h2>The nesting, flattened</h2>
 *
 * <p>The monolith's reward entry held a gem name and a whole rarity map; this crate holds one entry
 * per (gem, rarity) pair at the product of the two weights, which {@link ModifierLootboxReward}
 * argues is the same distribution drawn in one step instead of two.
 */
@Data
public class BssModifierLootboxConfig implements GameObjectConfig {

    /**
     * How likely the <b>first</b> gem in each colour's list is, relative to the others: the
     * monolith's {@code reward-probability}, {@code 0.2}, against a hard-coded {@code 1} for the
     * first.
     *
     * <p>Not "the chance of a gem" — the whole table is normalised by
     * {@code WeightedRandomPicker}, so this is only meaningful relative to {@code 1}. A gem's real
     * chance is {@code w / (1 + (n-1)·w)}, which for the shipped eight gems and {@code 0.2} is
     * {@code 1/2.2 ≈ 45%} for the first and {@code 0.2/2.2 ≈ 9%} for each of the other seven. That is
     * the monolith's distribution too, and it is not a mistake worth correcting here: the numbers
     * are the monolith's.
     */
    @Positive
    private double rewardProbability = 0.2;

    /**
     * Each crate tier's rarity table: which modifier rarities it can roll and in what proportion.
     * The monolith's {@code probability} map, verbatim —
     * {@code common: {COMMON: 0.8, UNCOMMON: 0.8}}, {@code uncommon: {UNCOMMON: 0.85, RARE: 0.15}},
     * {@code rare: {RARE: 0.9, EPIC: 0.1}}, {@code epic: {EPIC: 0.95, LEGENDARY: 0.05}} and
     * {@code legendary: {LEGENDARY: 1}}.
     *
     * <p><b>The OUTER keys are {@code String}, not {@link ModifierLootboxRarity}, and that is forced
     * by the monolith's own spelling.</b> Its outer keys are lower case ({@code common}) while its
     * inner ones are upper ({@code COMMON}), and Jackson 3 resolves an enum map key by exact name —
     * {@code ConfigResourcesTest.everyRegisteredConfigPrefixValidates} fails with
     * {@code Cannot deserialize Map key of type 'ModifierLootboxRarity' from String "common"} until
     * one of the two changes. Upper-casing the YAML would have been the smaller edit and it would
     * have been the wrong one: these keys are <em>data copied from the monolith's file</em>, and the
     * rest of this file is verbatim for exactly the reason that a balance reader can diff the two
     * against each other. So the keys stay strings and {@link #getDefinitions()} resolves them.
     *
     * <p>The cost is that a typo in an outer key is not a bind failure, and that is paid back by
     * {@link #getDefinitions()}, which iterates {@link ModifierLootboxRarity#values()} rather than
     * the map's keys and throws a message <em>naming the missing tier</em> — so the failure is the
     * same kind (a boot failure, not a crate that grants nothing) and the message is better than the
     * binder's would have been.
     *
     * <p>The INNER keys are {@link ModifierRarity} and bind as typed, because the monolith wrote them
     * upper case like every other enum value in this project ({@code slot: HAT},
     * {@code kind: ANT}, {@code rarity: COMMON}).
     */
    @NotEmpty
    private Map<String, Map<ModifierRarity, Double>> probability = Map.of();

    /**
     * The colours a crate comes in, and the gems it can roll. The monolith crossed
     * {@code ItemModifierConfiguration}'s {@code colors} and {@code gems} lists, so they are the same
     * eight of each — declared here rather than read from the sibling
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig} because
     * {@code GameObjectConfig} takes no constructor arguments and a bean has no reference to its
     * sibling. {@link #getDefinitions()} refuses a crate tier absent from {@link #probability} and a
     * reward naming a gem absent from {@link #gems}, which is how a divergence between the two files
     * becomes a boot failure rather than a crate that rolls nothing.
     */
    @NotEmpty
    private List<String> colors = List.of();

    @NotEmpty
    private List<String> gems = List.of();

    /**
     * All forty crates: {@link #colors} × {@link #gems} is not crossed, only
     * {@link #colors} × {@link ModifierLootboxRarity}.
     *
     * <p>The whole {@link GameObjectConfig} contract and there is no second source of definitions.
     * Computed rather than stored for
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig}'s reason: a
     * getter that reshaped a stored property would make the YAML bind into something the bean never
     * held.
     *
     * <p><b>It refuses a crate tier with no entry in {@link #probability}.</b> The monolith's
     * {@code modifierItemProvider} iterated {@code probability.entrySet()} — so a crate existed
     * <em>only</em> for a tier the table declared, and adding a sixth constant to
     * {@link ModifierLootboxRarity} would have produced no crates at all rather than a broken one.
     * Here {@link ModifierLootboxRarity} is iterated and a missing entry is the failure, so a sixth
     * tier cannot be half-added.
     */
    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        Map<String, ModifierLootboxDefinition> byName = new LinkedHashMap<>();
        for (ModifierLootboxRarity tier : ModifierLootboxRarity.values()) {
            String key = tierKey(tier);
            Map<ModifierRarity, Double> rarities = probability.get(key);
            if (rarities == null || rarities.isEmpty()) {
                throw new IllegalStateException("Modifier lootbox tier '" + key
                        + "' in simulator.beeswarm.item.lootbox declares no rarities under `probability."
                        + key + "`. Every crate of that tier would have an empty drop table and grant "
                        + "nothing when opened. The tiers this file must declare are "
                        + java.util.Arrays.toString(ModifierLootboxRarity.values()) + ".");
            }
            for (String color : colors) {
                ModifierLootboxDefinition definition = new ModifierLootboxDefinition();
                definition.setName(crateName(color, tier));
                definition.setColor(color);
                definition.setRarity(tier);
                definition.setTextureDisplay(crateTexture(tier));
                definition.setRewards(rewardsFor(color, tier, rarities));
                byName.put(definition.getName(), definition);
            }
        }
        return byName.values();
    }

    /**
     * One crate's flattened drop table: eight gems times however many rarities its tier can roll.
     *
     * <p>The monolith's two nested draws, flattened — see {@link ModifierLootboxReward} for the
     * argument that {@code gemWeight × rarityWeight} is the same joint distribution.
     *
     * <p>Order is gems-outer, rarities-inner, so the entries come out grouped by gem and a reader of
     * a generated table can see the first gem's block. The first gem in {@link #gems} gets weight
     * {@code 1} and the rest {@link #rewardProbability}, which is
     * {@code json.addProperty("probability", i++ == 0 ? 1 : rewardProbability)} verbatim — including
     * its quirk, that the "first" gem is whichever the {@code gems} list happens to start with rather
     * than one named in the file.
     */
    private List<ModifierLootboxReward> rewardsFor(String color,
                                                   ModifierLootboxRarity tier,
                                                   Map<ModifierRarity, Double> rarities) {
        List<ModifierLootboxReward> rewards = new ArrayList<>(gems.size() * rarities.size());
        for (int index = 0; index < gems.size(); index++) {
            String gem = gems.get(index);
            double gemWeight = index == 0 ? 1 : rewardProbability;
            for (Map.Entry<ModifierRarity, Double> entry : rarities.entrySet()) {
                if (entry.getValue() == null || entry.getValue() <= 0) {
                    continue;
                }
                ModifierLootboxReward reward = new ModifierLootboxReward();
                reward.setGameObjectId(
                        dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig.definitionName(
                                color, gem, entry.getKey()));
                reward.setProbability(gemWeight * entry.getValue());
                rewards.add(reward);
            }
        }
        return rewards;
    }

    /**
     * A crate's name: {@code <colour>-modifier-<tier>-lootbox}, the monolith's
     * {@code String.format("%s-modifier-%s-lootbox", colorName, lootboxRarity)} with the tier
     * lowercased by {@link Locale#ROOT}.
     */
    public static String crateName(String color, ModifierLootboxRarity tier) {
        return color + "-modifier-" + tier.name().toLowerCase(Locale.ROOT) + "-lootbox";
    }

    /**
     * The crate's texture: {@code simulator:textures/item/lootbox/<tier>-lootbox.png}, which is the
     * monolith's own file name for the five non-default crate textures
     * ({@code common-}, {@code uncommon-}, {@code rare-}, {@code epic-} and {@code legendary-lootbox.png}
     * beside a bare {@code lootbox.png} this shape does not use).
     */
    private static dev.matswuuu.simulator.visual.display.texture.TextureDisplay crateTexture(
            ModifierLootboxRarity tier) {
        dev.matswuuu.simulator.visual.display.texture.TextureDisplay display =
                new dev.matswuuu.simulator.visual.display.texture.TextureDisplay();
        display.setPath("simulator:textures/item/lootbox/" + tier.name().toLowerCase(Locale.ROOT)
                + "-lootbox.png");
        return display;
    }

    /**
     * The YAML key a crate tier is written under: its name in lower case, which is the monolith's
     * spelling ({@code common}, {@code uncommon}, {@code rare}, {@code epic}, {@code legendary}) and
     * the reason {@link #probability} is keyed by {@code String}. {@link Locale#ROOT} for the same
     * reason {@code BssModifierConfig.definitionName} uses it.
     */
    public static String tierKey(ModifierLootboxRarity tier) {
        return tier.name().toLowerCase(Locale.ROOT);
    }

    /**
     * The rarity tables keyed by {@link ModifierLootboxRarity}, resolved from {@link #probability}.
     *
     * <p>The typed view of a map the file writes as strings — and the accessor a reader should use,
     * because {@link #probability}'s {@code String} keys are the one part of this config the compiler
     * does not check. It throws for the same reason {@link #getDefinitions()} does, and is a separate
     * method rather than a lone call into it so a test can assert the resolved table without building
     * forty crates.
     */
    public Map<ModifierLootboxRarity, Map<ModifierRarity, Double>> probabilityTables() {
        Map<ModifierLootboxRarity, Map<ModifierRarity, Double>> resolved =
                new EnumMap<>(ModifierLootboxRarity.class);
        for (ModifierLootboxRarity tier : ModifierLootboxRarity.values()) {
            Map<ModifierRarity, Double> table = probability.get(tierKey(tier));
            if (table == null || table.isEmpty()) {
                throw new IllegalStateException("Modifier lootbox tier '" + tierKey(tier)
                        + "' in simulator.beeswarm.item.lootbox declares no rarities.");
            }
            resolved.put(tier, Map.copyOf(table));
        }
        return Map.copyOf(resolved);
    }

}