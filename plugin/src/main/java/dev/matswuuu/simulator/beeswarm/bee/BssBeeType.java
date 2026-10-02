package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.util.List;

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
 * <h2>Seven of the monolith's nine fields are here, and the two that are not are named</h2>
 *
 * <p>{@code BeeType} declared nine: {@code name}, {@code color}, {@code rarity}, {@code gatherAmount},
 * {@code productionAmount}, {@code damage}, {@code passives}, {@code abilities} and {@code
 * giftedBonus} — of which seven are here.
 *
 * <ul>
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
 * {@link #passives()} is a list of ids and not a {@code Stat}, so it does not change that claim.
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

    /**
     * What this species does by itself. The monolith's {@code Set<PassiveAbility>}, retyped to the
     * enum this slice ported.
     *
     * <h2>This field was dropped on a claim that was false, and the flame/bubble slice restored it</h2>
     *
     * <p>An earlier version of this class documented the field as "defaulted to
     * {@code Collections.emptySet()} in the class and <b>present in no entry of its own
     * {@code beeType.yml}</b>", and {@code configs/bee.yml} shipped without it. That is wrong.
     * {@code beeswarm/bee/beeType.yml} at {@code e08774ee} declares {@code passives:} in exactly
     * <b>four</b> entries:
     *
     * <pre>{@code
     *   name: bubble   -> passives: [ GATHERING_BUBBLE ]
     *   name: diamond  -> passives: [ GATHERING_BUBBLE ]
     *   name: fire     -> passives: [ GATHERING_FLAME  ]
     *   name: demon    -> passives: [ GATHERING_FLAME  ]
     * }</pre>
     *
     * <p>Those four are the <b>only</b> producers either subsystem ever had:
     * {@code BeeGatherFlameEventListener} and {@code BeeGatherBubbleEventListener} both gate on
     * {@code bee.getBeeType().getPassives()}, and without the field there is no gate to evaluate and
     * no way to spawn a flame or a bubble at all.
     *
     * <h2>{@code List<PassiveAbility>} rather than {@code List<String>}, and the enum exists now</h2>
     *
     * <p>It was {@code List<@NotBlank String>} because {@link PassiveAbility} was not ported, and this
     * javadoc said so: <i>"Jackson would resolve {@code GATHERING_FLAME} to the enum constant if the
     * enum existed, but it does not, and inventing a one-constant enum would make the other five ids
     * unspellable in the same file."</i> The enum now exists with all six constants, and that sentence
     * is the reason this field is not a string any more. The difference is not cosmetic: a YAML id
     * that matches no constant is now a <b>{@code reload()} failure naming the prefix</b> rather than a
     * bee species whose passive silently never fires — which is the defect class this port has been
     * bitten by twenty-one times, in the {@code Stat.canMerge} shape. Verified against the platform's
     * own config mapper rather than assumed.
     *
     * <p><b>A {@link List} and not a {@link java.util.Set}, for a reason that is about the file and not
     * about the platform.</b> An earlier version of this comment justified the {@code List} by
     * claiming "the platform has no deserialiser for {@code Set<String>} on a config bean". <b>That is
     * false</b> — a {@code Set<String>} binds through
     * {@link dev.matswuuu.simulator.config.ConfigResourcesTest#platformConfigMapper()} with no
     * trouble, and so does a {@code Set<PassiveAbility>}, which is what
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier#getPassives()} now
     * holds. The list is kept because {@code configs/bee.yml} writes a block sequence of one element
     * and the monolith's set had exactly one element per entry anyway, so a set would change nothing
     * a reader can see; the corrected reason is recorded here so the false one is not inherited.
     *
     * <p>Duplicates in the YAML are inert: nothing iterates this list except a
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener}'s {@code contains}.
     *
     * <p>Empty by default, exactly as the monolith's {@code Collections.emptySet()} was, so the
     * thirty-three types that declare nothing still declare nothing.
     */
    @NotNull
    private List<PassiveAbility> passives = List.of();

}