package dev.matswuuu.simulator.beeswarm.item.lootbox;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * One line of a crate's drop table: the modifier it can grant and how likely that is.
 *
 * <p>The monolith's reward entry inside a {@code ModifierLootboxItem}, which was
 * {@code {"clazz": "item-modifier", "name": "<colour>-<gem>", "probability": …, "rarities": {…}}},
 * with the two halves <b>flattened</b> into this one object.
 *
 * <h2>Why the flattening is exact rather than a compromise</h2>
 *
 * <p>The monolith picked a gem and then picked a rarity, weighted independently:
 * {@code LootboxModifierConfiguration.modifierItemProvider} wrote one reward per gem with
 * {@code probability = i++ == 0 ? 1 : rewardProbability}, and attached the whole crate's
 * {@code rarities} map to it; {@code ItemModifierRewardHandler} then drew a rarity from that map. So
 * P(gem g, rarity r) = P(gem g) × P(rarity r | crate).
 *
 * <p>This platform's {@code LootBoxRewardDefinition} — read out of the resolved jar with
 * {@code javap} — is {@code {gameObjectId, probability}}, and {@code LootBoxService.roll} picks a
 * single reward out of the set with {@code WeightedRandomPicker}, which normalises by the total. So
 * writing one reward per (gem, rarity) pair at {@code gemProbability × rarityProbability} gives
 * P(pair) = P(gem)·P(rarity) after normalisation — <b>the same distribution, sampled in one draw
 * instead of two.</b> That is what
 * {@link dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig} generates.
 *
 * <p>What the flattening gives up is the ability to express a conditional that is not independent —
 * "a LEGENDARY is only possible from a LEGENDARY crate" — and the monolith's own table has no such
 * case: every crate's rarity map already restricts which rarities it can produce.
 *
 * <h2>{@code gameObjectId} is the modifier's definition name</h2>
 *
 * <p>{@code red-starshard-common}, i.e. what {@code gameObjectService.create} is called with. The
 * monolith's {@code "name"} half was only {@code <colour>-<gem>} because the rarity was a second
 * dimension; here the two are one string, because {@code BssModifierConfig} names its definitions
 * with the monolith's <em>id</em>. See that class.
 */
@Data
public class ModifierLootboxReward {

    /**
     * The modifier definition this entry can grant, by name. {@code @NotBlank}: an entry naming
     * nothing would be a {@code null} {@code gameObjectId}, and the handler's
     * {@code gameObjectService.create} would throw on the first crate opened rather than at boot.
     */
    @NotBlank
    private String gameObjectId;

    /**
     * How likely this entry is, relative to the others in the same crate. <b>Not required to sum to
     * one</b> — {@code WeightedRandomPicker} normalises by the total, which is what makes the
     * flattened products above exact.
     *
     * <p>{@code @Positive} rather than {@code @PositiveOrZero}: the monolith's first gem had weight
     * {@code 1} and the other seven {@code rewardProbability} of {@code 0.2}, and every rarity weight
     * in its table was between {@code 0.05} and {@code 1}. A zero or negative weight is not a rarer
     * reward, it is an unreachable one, and a crate whose whole table is zero would make
     * {@code pick()} return a reward of probability zero or throw while walking a zero total — both
     * are caught here instead.
     */
    @Positive
    private double probability;

}