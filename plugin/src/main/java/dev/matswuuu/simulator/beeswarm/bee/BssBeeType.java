package dev.matswuuu.simulator.beeswarm.bee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

/**
 * One entry of the monolith's {@code beeswarm/bee/beeType.yml}: a bee species, and the three
 * numbers every bee of that species earns.
 *
 * <p>Ported from {@code dev.matswuuu.beeswarm.bee.configuration.BeeType}. It is the config half of
 * what the monolith kept in one class with the runtime half — {@code Bee} held a {@code BeeType} and
 * derived its production from it, and {@link BeeSwarmPlayer.BeeEntry} here holds only a type name,
 * so the numbers have to live somewhere reachable by that name. They live here, and
 * {@link BeeTypeAmounts} is the class that joins them back up.
 *
 * <p>It is <b>not</b> a {@link dev.matswuuu.simulator.game.GameObjectDefinition} and the config that
 * holds these is <b>not</b> a {@link dev.matswuuu.simulator.game.GameObjectConfig}: a bee type is not
 * an item, nothing grants one, nothing buys one, and it has no texture, display name or description.
 * {@link dev.matswuuu.simulator.beeswarm.badge.BssBadgeConfig} is the sibling shape — a game config
 * that is not registered with {@code gameObjectService} — and {@code BssAmuletConfig} is the
 * contrast.
 *
 * <h2>Six of the monolith's eight fields are here, and the two that are not are named</h2>
 *
 * <p>{@code BeeType} declared eight: {@code name}, {@code color}, {@code rarity}, {@code gatherAmount},
 * {@code productionAmount}, {@code damage}, {@code passives}, {@code abilities} and {@code
 * giftedBonus} — nine, of which six are here.
 *
 * <ul>
 *   <li><b>{@code passives}</b> — the monolith's {@code Set<PassiveAbility>}, defaulted to
 *       {@code Collections.emptySet()} in the class and <b>present in no entry of its own
 *       {@code beeType.yml}</b>. There is nothing to migrate, and a field defaulted to empty that
 *       nothing writes would be a constant that reads as a feature.</li>
 *   <li><b>{@code abilities}</b> — a {@code Map<String, BeeAbilityProperties>} of ability name to a
 *       probability and, for {@code inspire}, a {@code gifted} flag. Read only by
 *       {@code BeeService.createBee}, which rolls one {@code AbstractAbility} per entry onto the bee,
 *       and by four menus. <b>The abilities themselves are already ported</b> — {@code
 *       configs/ability.yml} holds all thirty-five of them across nineteen prefixes — but nothing
 *       consumes a per-bee roll yet: {@code ServerBeeAbilityHandler} does not exist, which is the
 *       gap slice 7 recorded, and {@code BeeAbilityHandler}'s own javadoc says why registering it
 *       now would cost players their swarm formation and pay nothing. A probability roll with no
 *       consumer is a dice result nothing reads.</li>
 *   <li><b>{@code giftedBonus}</b> — a {@code Map<String, Stat>} granting a gifted bee a larger
 *       amount. <b>No bee on this platform can be gifted</b>: {@code BeeEntry} is a frozen document
 *       element holding {@code type}, {@code level} and {@code bond} and nothing else, and
 *       {@link ServerBee#isGifted()} is a constant {@code false} for the same reason — see its class
 *       comment. Porting thirty-odd stat entries that only a gifted bee could ever read would put
 *       thirty-odd entries of this prefix into
 *       {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES}, where a single mistyped
 *       stat type is dropped silently by {@code Stat.canMerge} and nothing else would notice. The
 *       gifting wave carries this map, retyped.</li>
 * </ul>
 *
 * <p>So this prefix grants <b>no stat</b>, which is a claim the test suite enforces the same way
 * {@code configs/specialItem.yml}'s does — see {@code configs/bee.yml}'s own header and
 * {@code BssBeeTypeWiringTest.theCatalogueGrantsNoStatAndSoThisIsNotAStatReferencingPrefix}.
 *
 * <h2>Why the three numbers are boxed and validated rather than {@code int}</h2>
 *
 * <p>{@code baby} carries {@code damage: 0}, so {@code @Positive} is wrong for all three. And an
 * absent key is <b>indistinguishable from a literal zero</b> on a primitive, which would let a typo
 * in a thirty-seven-entry file silently halve a bee's income — the exact defect class this port has
 * been bitten by repeatedly. {@code @NotNull} on an {@code Integer} turns "the key is missing" into a
 * {@code reload()} failure naming the prefix, while {@code @PositiveOrZero} still lets {@code baby}'s
 * real zero through.
 */
@Data
public class BssBeeType {

    /** The species key, and the string {@link BeeSwarmPlayer.BeeEntry#getType()} holds. */
    @NotBlank
    private String name;

    /** See {@link BssBeeColor}, and for why this is not {@code PollenColor}. */
    @NotNull
    private BssBeeColor color;

    /** What an egg of {@link dev.matswuuu.simulator.beeswarm.item.egg.BssEggKind#RANDOM} rolls over. */
    @NotNull
    private BssBeeRarity rarity;

    /**
     * What one completed gathering flight is worth, before the level scaling in
     * {@link BeeTypeAmounts#GATHER_PERCENT}. The monolith's {@code beeType.getGatherAmount()}.
     *
     * <p>{@code 2} for an ordinary bee, {@code 10} for {@code bear} and {@code photon}.
     */
    @NotNull
    @PositiveOrZero
    private Integer gatherAmount;

    /**
     * What one completed hive spin contributes, before the level scaling in
     * {@link BeeTypeAmounts#PRODUCTION_PERCENT}. The monolith's {@code
     * beeType.getProductionAmount()}.
     *
     * <p><b>This is the number that was missing for two waves.</b> {@code basic} carries {@code 20}
     * and {@code diamond} carries {@code 250}, and
     * {@link dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource} refused rather than guess at
     * either. Every hive payout in this port was a throw until this class existed.
     */
    @NotNull
    @PositiveOrZero
    private Integer productionAmount;

    /**
     * The monolith's {@code beeType.getDamage()}, scaled by {@code BeeUtil.DAMAGE}.
     *
     * <p>Carried because it is a number in the same file and free to carry, and read by nothing: the
     * mob combat that would consume it is {@code deferred | later}, and no stat on this platform
     * carries it. {@code baby}'s {@code 0} is real content, and it is the reason the field is
     * {@code @PositiveOrZero} rather than {@code @Positive}.
     */
    @NotNull
    @PositiveOrZero
    private Integer damage;

}