package dev.matswuuu.simulator.beeswarm.item.modifier;

import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * One stat modifier as {@code modifier.yml} declares it: the monolith's
 * {@code dev.matswuuu.beeswarm.data.item.modifier.definition.StatItemModifierDefinition}, which was
 * {@code name}, {@code texture}, {@code ModifierRarity rarity}, {@code Set<ModifierType> targetType},
 * {@code Set<PassiveAbility> passives}, {@code IntRange amount} and {@code Set<StatRange> stats}.
 *
 * <p>A {@link GameObjectDefinition} rather than a {@link GameObject}, which is the platform's split
 * ({@code AlienEggDefinition} → {@code AlienEgg}) and what keeps a live modifier from aliasing a
 * shared config bean. The counterpart is {@link StatItemModifierFactory}.
 *
 * <h2>{@code amount} and {@code stats} are one object, and that is the port's central claim</h2>
 *
 * <p>The monolith's {@code amount} + {@code stats} pair is, field for field and statement for
 * statement, the platform's {@link StatRangeSet}: a {@code count} to take and a set of ranges to take
 * it from. {@code StatItemModifierDefinition.createModifier} drew {@code amount.getRandom()}, copied
 * {@code stats} into a list, {@code Collections.shuffle}'d it, and walked it taking
 * {@code amount} entries into a map keyed by {@code stat.getName()}; and
 * {@code StatRangeSet.random()} — read out of the resolved
 * {@code dev.matswuuu.simulator:commons:1.0.0-SNAPSHOT} jar with {@code javap -c}, because
 * simulator-core's source tree has diverged from what the build publishes — is
 * {@code count.random()}, then {@code new ArrayList<>(stats)}, then {@code Collections.shuffle},
 * then {@code subList(0, count).stream().map(StatRange::random)}.
 *
 * <p>Same operations, same order, same result distribution. So the definition holds one
 * {@link StatRangeSet} and the roll <em>is</em> {@code statRangeSet.random()} — not a reimplementation
 * of it, which is the whole reason no slice before this one wrote a roll. Two differences are worth
 * naming because both are the monolith's:
 *
 * <ul>
 *   <li><b>{@code subList(0, count)} throws where the monolith's loop did not.</b> The monolith walked
 *       with {@code if (i++ == amount) break;}, so a {@code count} larger than the number of ranges
 *       simply yielded every range and rolled a smaller modifier. {@code subList} raises
 *       {@link IndexOutOfBoundsException}. {@link dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig}
 *       refuses a count above its own size at boot for exactly this reason, so the throw is only
 *       reachable from a hand-built definition.</li>
 *   <li><b>The result is a {@code Set<Stat>}, not a {@code Map<String, Stat>}.</b> The monolith keyed
 *       by {@code stat.getName()}, which deduplicated two ranges with the same name; a
 *       {@code LinkedHashSet<Stat>} keeps both, and {@code Stat.equals} includes the value so two
 *       rolls of the same range with different values are distinct entries. In practice no generated
 *       colour has a repeated stat name, and {@link BssModifierConfig} rejects a hand-written set that
 *       does — so the two shapes agree on the shipped catalogue and the {@code Set} is the platform's.</li>
 * </ul>
 *
 * <h2>{@code targetType} is not here</h2>
 *
 * <p>The monolith's {@code Set<ModifierType> targetType} — {@code ALL TOOL SPRINKLER HAT BAG BELT
 * BOOTS} — was commented out at both ends: {@code ItemModifier}'s own field was
 * {@code // Set<ModifierType> targetType = …}, the characteristics loop that printed it was
 * commented out, and {@code createBaseModifier}'s {@code setTargetType} call was commented out too.
 * So it was dead in the monolith and is absent here. {@code ModifierType} is not ported, and a
 * seven-constant enum nothing reads would be the same lie {@link dev.matswuuu.simulator.beeswarm.item.EquipmentSlot}
 * refuses for a slot. The only declared modifier — {@code start-modifier-common} — carried
 * {@code targetType: [ALL]} anyway.
 *
 * <h2>{@link #name()} is the monolith's {@code ItemModifier.id}</h2>
 *
 * <p>The monolith's {@code createBaseModifier} built
 * {@code setId(String.format("%s-%s", this.name, rarity.name().toLowerCase()))} while leaving the
 * five definitions of one colour-gem pair sharing a single {@code name} of {@code <colour>-<gem>}.
 * That is not portable: {@code GameObjectService.cacheConfig} keys every registered definition by
 * {@code getName()} across all {@code GameObjectConfig}s and throws on a duplicate, so 64 shared names
 * would be a boot failure. The definition's name here is therefore the monolith's <b>id</b> —
 * {@code red-starshard-common} — which is also what {@code ItemModifierConfiguration.getDefinition(id)}
 * looked the modifier up by, so nothing else changes. See {@link BssStatItemModifier}'s class comment
 * for where the random instance name went.
 *
 * @see BssStatItemModifier
 * @see StatItemModifierFactory
 */
@Data
public class StatItemModifierDefinition implements GameObjectDefinition<BssStatItemModifier> {

    /**
     * The definition's own name, which is also its {@link GameObject} key and the string
     * {@code gameObjectService.create} is called with. {@code @NotBlank} rather than optional: a
     * nameless definition is a definition nothing can be created from, and it binds without complaint.
     */
    @NotBlank
    private String name;

    private String displayName;

    /** Optional. Absent, a modifier's description is blank — see {@code BssItem.getDescription()}. */
    private String description;

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The modifier's rarity, and therefore its upgrade cap through
     * {@link BssStatItemModifier#getMaxLevel()}. Also what the generated catalogue's ordinal
     * multiplier and {@link ModifierRarity#carriesColourPassives()} gate on.
     */
    @NotNull
    private ModifierRarity rarity;

    /**
     * The passive abilities this modifier contributes. The monolith's {@code Set<PassiveAbility>},
     * as a {@link List} on this platform.
     *
     * <p><b>The list here and the set on the instance are deliberate and they are the monolith's
     * asymmetry.</b> The definition's YAML key is a block sequence, so a list is what binds;
     * {@link BssStatItemModifier#getPassives()} is a {@code Set} so that a hand-written definition
     * listing one id twice cannot count twice toward
     * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants#PASSIVE_COUNT}. The
     * monolith made the same split the same way — {@code ItemModifier.passives} was a
     * {@code Set} while the definition's declaration site was a sequence.
     *
     * <p>Was {@code List<String>}, for {@link BssStatItemModifier#getPassives()}'s stated reason —
     * which was "the wave that ports passives turns this into the set", and that wave is this one.
     */
    private List<PassiveAbility> passives = List.of();

    /**
     * The roll: how many of {@link StatRangeSet#getStats()} to take, and what each is worth.
     *
     * <p><b>Nested rather than two fields</b> for {@link dev.matswuuu.simulator.beeswarm.item.AmuletBuff}'s
     * reason: {@code amount} and {@code stats} are one fact — "take N of these" — and
     * {@link StatRangeSet} is already the platform's object for it, so flattening it would leave the
     * roll as two fields with nothing tying them together and a {@code StatRangeSet} assembled by
     * hand at the one place that uses it. It also makes {@link BssModifierConfig}'s prefix reachable
     * by {@link dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest}'s stat collector, which
     * descends {@code dev.matswuuu.simulator.} beans to their {@code StatRange} leaves and stops
     * there — that is what makes the declared-type guard below cover all 320 generated definitions
     * and the one declared one rather than a subset.
     */
    @Valid
    @NotNull
    private StatRangeSet statRangeSet;

    @Override
    public boolean supports(GameObject object) {
        // The class check is AmuletDefinition's, ToolDefinition's and ArmorDefinition's, and it is
        // not decoration: normalize() is called with whatever the factory produced, and the factory
        // is chosen by definition type, so the only way a wrong type arrives is a future sibling
        // reusing this definition. Comparing names alone would then re-apply a modifier's config to a
        // crate - and the two families deliberately share a prefix's worth of vocabulary.
        if (!(object instanceof BssStatItemModifier)) {
            return false;
        }
        return GameObjectDefinition.super.supports(object);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}