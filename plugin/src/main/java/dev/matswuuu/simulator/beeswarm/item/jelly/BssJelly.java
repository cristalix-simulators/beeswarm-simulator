package dev.matswuuu.simulator.beeswarm.item.jelly;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.TreeMap;

/**
 * A jelly: the monolith's {@code dev.matswuuu.beeswarm.data.item.jelly.Jelly}, which was an
 * {@code InventoryItem} plus a {@code double giftedChance}, a {@code Map<Rarity, Double> chances} and
 * a {@code Set<Rarity> availableRarities}.
 *
 * <p>It is a <b>sibling</b> of {@link dev.matswuuu.simulator.beeswarm.item.BssItem}, not a subtype,
 * for the reason {@link dev.matswuuu.simulator.beeswarm.item.special.BssSpecialItem} is one: a jelly
 * is not equippable and it grants no stat while it is held. It is also not {@code HasStats}, so this
 * prefix must stay out of {@code ConfigResourcesTest}'s {@code STAT_REFERENCING_PREFIXES} — which
 * fails any listed prefix yielding zero references.
 *
 * <p><b>It is not in {@code item/special/}, and that was a choice.</b> {@code item/special} is the
 * monolith's {@code item.special.*} family — the five {@code UsableItem}s — and one of those five is
 * called {@code jellybeans}, which is a <b>different object entirely</b>: a stackable token that
 * spawns bee ability tokens on a field, not a reroll of a bee's species. Putting this class beside
 * {@code BssSpecialItem} would put two things named jelly one package apart with nothing but the word
 * to tell them apart, and {@code BssSpecialItemConfig}'s prefix is
 * {@code simulator.beeswarm.item.special}. The monolith's own path is {@code item/base/jelly} beside
 * {@code item/base/treat} and {@code item/base/egg}, and so is this.
 *
 * <h2>{@link #chanceLadder()} is the shape everything reads, and it is not the map</h2>
 *
 * <p>The monolith's {@code Jelly.getChances()} returned
 * {@code new TreeMap<Rarity, Double>(Comparator.comparingDouble(chances::get))} — a map keyed by
 * <b>the chance value</b>, ascending. So for royal-jelly the ladder reads MYTHIC (0.00002), LEGENDARY
 * (0.0002), EPIC (0.001538), RARE (1.0), which is the REVERSE of the file and is the point: the chance
 * is how <em>likely</em> a rarity is on an unconstrained roll, and its reciprocal is how many jellies
 * buy it <em>for certain</em>.
 *
 * <p>Three things follow, and the third is the single most mis-portable fact about a jelly:
 *
 * <ol>
 *   <li>{@link #guaranteedRequired(BssBeeRarity)} is {@code (int)(1 / chance)} — <b>one</b> jelly for
 *       RARE, 650 for royal jelly's EPIC, 5 000 for LEGENDARY and fifty million for MYTHIC. <b>So RARE
 *       is the CHEAPEST rung and MYTHIC the dearest</b>, even though {@link BssBeeRarity} orders them
 *       the other way round. A reader who takes the ladder's own order as the rarity order gets every
 *       price inverted, and nothing about it would fail loudly.</li>
 *   <li>Given {@code amount}, the guaranteed rarity is the <b>dearest</b> affordable rung: the
 *       monolith walks {@code Collections.reverse(sequencedKeySet())} — cheapest first — and keeps
 *       overwriting, so the last affordable rung wins.</li>
 *   <li>Each <b>extra</b> jelly steps one rung <b>rarer</b>, because {@link #nextRarity} is a
 *       {@code lowerKey} on a ladder ascending by <em>chance</em>, and the next-smaller chance is the
 *       rarer rarity. It stops when the requested floor is reached or the budget runs out. So a jelly
 *       with no floor simply rerolls at the guaranteed rarity, and a jelly asked for "at least EPIC"
 *       spends its surplus climbing towards EPIC, one step per jelly, each step with that rung's own
 *       chance.</li>
 * </ol>
 *
 * <p><b>A tie in {@link #chances} is a config defect and the ladder is empty.</b> A {@code TreeMap}
 * keyed by a value-derived comparator treats two rarities sharing a value as EQUAL, so the second
 * {@code put} silently replaces the first and one rarity leaves the ladder with no error — a jelly
 * that quietly became easier. Neither shipped jelly has a tie, so this is invisible today, which is
 * exactly the shape of defect this port keeps being bitten by. So the ladder is built by hand and a
 * collision empties it, which makes {@link BssJellyTransformService} refuse the jelly by name, and
 * {@link dev.matswuuu.simulator.beeswarm.item.jelly.config.BssJellyConfig} rejects it at boot naming
 * both rarities.
 *
 * <p>Computed on every call rather than cached, because the map behind it is refilled by
 * {@link JellyItemFactory#normalize} on every login and every reload and a cached ladder would be a
 * field both have to remember to clear.
 *
 * <h2>{@link CountableItem}, for the reason it is on {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat}</h2>
 *
 * <p>A jelly is used by count: {@code JellyManager.transformBee} consumed {@code usedAmount} units of
 * a stack, which could be fewer than were requested, and the platform's
 * {@code UseItemHandler.takeItem} <b>removes the whole entry</b> for an object that is not
 * {@code CountableItem}. A jelly that were not countable would have the player's whole stack destroyed
 * by one use of one unit.
 *
 * <h2>{@link #giftedChance} is carried and never read, and that is a named gap</h2>
 *
 * <p>The monolith rolled it once for the guaranteed step and once per extra unit and passed the result
 * to {@code EggManager.transform}, which called {@code BeeService.giftBee} to merge the bee type's
 * {@code giftedBonus} stat map in or out. <b>None of that is reachable here</b>:
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry} is a frozen document element
 * holding {@code type}, {@code level} and {@code bond}, so there is nowhere for a {@code gifted} flag
 * to live, and {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} is a constant
 * {@code false} for that reason. The value is carried so the gifting wave finds it — {@code star-jelly}
 * is {@code 1}, which would gift every bee it touched — and it is on the item rather than dropped so
 * {@code jelly.yml} needs no second edit then.
 */
@Data
public class BssJelly implements GameObject, CountableItem {

    /**
     * The section string, {@code "jelly"}, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}.
     *
     * <p>The monolith's {@code AbstractItem.TYPE_MAP} key verbatim. Like every other Beeswarm item type
     * it has no case in the platform's {@code SimulatorPlayerInventory.getSection} switch, so jellies
     * share the {@code OTHER} section — deliberately, since adding a section means editing
     * simulator-core.
     */
    public static final String TYPE = "jelly";

    private String name;
    private String displayName;

    /** Empty unless the config says otherwise; see {@link #getExtraDescription()}. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The chance a jelly produces a <b>gifted</b> bee. Carried, read by nothing; see the class comment.
     */
    @PositiveOrZero
    private double giftedChance;

    /**
     * Rarity to chance, the monolith's {@code Map<Rarity, Double> chances}. An {@link EnumMap} at
     * runtime so iteration is in {@link BssBeeRarity} order and a lookup is exact; the declared type
     * is {@code Map} because Jackson builds the setter's argument from it, which is
     * {@link dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument}'s reason for
     * declaring its maps as {@code Map} too.
     */
    @NotEmpty
    private Map<BssBeeRarity, Double> chances = new EnumMap<>(BssBeeRarity.class);

    /**
     * The rarities this jelly may be applied to at all — the monolith's {@code Set<Rarity>
     * availableRarities}, read once by {@code JellyManager.transformBee} as a refusal.
     *
     * <p>Both shipped jellies declare {@code COMMON, RARE, EPIC, LEGENDARY, MYTHIC}: every rarity a
     * shipped bee type can have except {@link BssBeeRarity#EVENT} and {@link BssBeeRarity#SECRET}.
     * That exclusion is the whole mechanic — a transform replaces the bee in place, and
     * {@code BeeService.createBee} would have to hand back a {@code certain-egg-<name>} for the one it
     * destroyed — so {@link BssJellyTransformService} refuses those two rather than making the refusal
     * happen by accident somewhere downstream.
     */
    @NotEmpty
    private Set<BssBeeRarity> availableRarities = new LinkedHashSet<>();

    /** The stack count. {@link #one()} unless a document says otherwise. */
    private BigNumber quantity = one();

    /**
     * A fresh {@link BigNumber} of one, the monolith's {@code ShopProductDefinition} default and the
     * same method {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat#one()} declares.
     *
     * <p>A method and not a constant because {@code BigNumber}'s arithmetic mutates its receiver, so a
     * shared instance handed out by a getter would be corrupted by the first caller that added to it.
     * Declared here rather than shared with the two families beside it because they are siblings and a
     * dependency for a two-line factory buys nothing.
     */
    public static BigNumber one() {
        return new BigNumber(1);
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * Empty, and that is a claim rather than a default.
     *
     * <p>The monolith's {@code Jelly} declared no {@code characteristics}, so its tooltip was empty too.
     * A jelly's content is what it transforms a bee into, which the client learns from the transform
     * response, and {@link #getExtraDescription()} has nowhere to interpolate a rarity into — the
     * ladder is four numbers with no localized names on this project.
     */
    @Override
    public List<String> getExtraDescription() {
        return List.of();
    }

    /**
     * {@link #chances} re-keyed into a ladder ordered by the chance <b>value</b>, ascending, and
     * unmodifiable.
     *
     * <p>The monolith's {@code getChances()}, minus the silent data loss. See the class comment: the
     * original was a {@code TreeMap} whose comparator derived from the value, so two rarities sharing a
     * chance compared equal and one replaced the other. This builds the map entry by entry and
     * <b>empties it on the first collision</b>, so a jelly that cannot be walked is a jelly that is
     * refused, and {@link BssJellyTransformService} says which two rarities collided.
     *
     * <p>Computed on every call rather than cached. It is four entries and it is read once per use,
     * and caching it on a Lombok {@code @Data} bean would be a field that {@link #normalize} and a
     * reload have to remember to clear — which is the class of bug {@code BeeSwarmPlayer} and
     * {@code BssAmulet} both exist to describe.
     *
     * @return the ladder, or an empty map if {@link #chances} holds two rarities with one chance
     */
    public NavigableMap<Double, BssBeeRarity> chanceLadder() {
        NavigableMap<Double, BssBeeRarity> ladder = new TreeMap<>();
        for (Map.Entry<BssBeeRarity, Double> entry : chances.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            BssBeeRarity replaced = ladder.put(entry.getValue(), entry.getKey());
            if (replaced != null) {
                // The collision the monolith swallowed. Named, not thrown: this runs on the read path
                // of a use, and the transform service is what turns an empty ladder into a refusal.
                return Collections.emptyNavigableMap();
            }
        }
        return Collections.unmodifiableNavigableMap(ladder);
    }

    /**
     * How many jellies are needed to be <b>guaranteed</b> {@code rarity}, which is the monolith's
     * {@code (int) (1 / probability)} — one for RARE, 650 for royal jelly's EPIC, fifty million for
     * its MYTHIC, so the rarest rarity is the most expensive. See the class comment.
     *
     * <p>A rarity this jelly has no chance for has no answer, and {@code OptionalLong.empty()} is it —
     * {@code BssJellyTransformService} never asks for one it cannot have, and a caller that did should
     * not be handed a made-up number.
     *
     * <p>Truncated, not rounded, because that is what the {@code (int)} cast is.
     */
    public OptionalLong guaranteedRequired(BssBeeRarity rarity) {
        Double chance = chances.get(rarity);
        if (chance == null || chance <= 0D) {
            return OptionalLong.empty();
        }
        return OptionalLong.of((long) (1 / chance));
    }

    /**
     * The next rung down the {@link #chanceLadder()} — the monolith's
     * {@code jelly.getChances().lowerKey(currentRarity)}, which was a {@code lowerKey} on a map keyed
     * by the chance VALUE and so finds the next <b>rarer</b> rarity: the ladder ascends by chance and
     * rarity is its reverse.
     *
     * <p><b>{@code lowerEntry} and not {@code lowerKey}, and that is not a style choice.</b> On the
     * JDKs this project builds and runs on — 21 and 25 — {@code NavigableMap.lowerKey(K)} has the
     * return type {@code K}, not the {@code V} it had through JDK 8's javadoc, so
     * {@code Optional.ofNullable(ladder.lowerKey(chance))} on a {@code NavigableMap<Double,
     * BssBeeRarity>} fails to compile with "inference variable T has incompatible bounds: equality
     * constraints BssBeeRarity, lower bounds Double". {@code lowerEntry} returns a
     * {@link Map.Entry} in every version, which is what this needs anyway — it hands back the key it
     * was asked about <em>and</em> the value, so the ladder is walked once instead of twice.
     *
     * @return the rarer of the two rungs adjacent to {@code rarity}, or empty when {@code rarity} is
     *         the dearest rung on the ladder or is not on it at all
     */
    public Optional<BssBeeRarity> nextRarity(BssBeeRarity rarity) {
        NavigableMap<Double, BssBeeRarity> ladder = chanceLadder();
        for (Map.Entry<Double, BssBeeRarity> rung : ladder.entrySet()) {
            if (rung.getValue() == rarity) {
                Map.Entry<Double, BssBeeRarity> below = ladder.lowerEntry(rung.getKey());
                return Optional.ofNullable(below == null ? null : below.getValue());
            }
        }
        return Optional.empty();
    }

    @Override
    public BigNumber getQuantity() {
        return this.quantity == null ? one() : this.quantity;
    }

    /**
     * Coerces a null to one rather than storing it, for
     * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat#setQuantity(BigNumber)}'s reason in
     * full: a stored null is an NPE in {@code addItem}'s merge on the second copy of the same name,
     * and a stored zero makes the first copy disappear.
     */
    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity == null ? one() : quantity;
    }

}