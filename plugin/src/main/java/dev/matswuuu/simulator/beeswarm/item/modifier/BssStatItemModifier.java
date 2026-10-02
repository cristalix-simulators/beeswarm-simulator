package dev.matswuuu.simulator.beeswarm.item.modifier;

import dev.matswuuu.simulator.beeswarm.passive.PassiveAbility;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.IdentifiableGameObject;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * A stat modifier: the monolith's {@code dev.matswuuu.beeswarm.data.item.modifier.StatItemModifier},
 * which was an {@code InventoryItem} plus a {@code Map<String, Stat> originalStats}, an
 * {@code int level}, a {@code ModifierRarity} and a {@code Set<PassiveAbility>}.
 *
 * <h2>It is a sibling of {@link dev.matswuuu.simulator.beeswarm.item.BssItem}, not a subtype</h2>
 *
 * <p>For the reason {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat} is one: a modifier is
 * not equippable. {@code BssItem}'s whole shape is an item you wear — it declares
 * {@code public abstract EquipmentSlot getSlot()} precisely because "there is no such thing as a
 * base item that is not equippable", and a modifier is exactly that thing. Making it a subtype would
 * have needed a {@code null} slot and would have turned {@code BssEquipment}'s
 * {@code .filter(item -> item.getSlot() != null)} refusal into a load-bearing filter rather than the
 * null-slot guard it is documented to be, for a family whose objects are never in the equipment map
 * at all.
 *
 * <p>It duplicates {@code name}, {@code displayName}, {@code description}, {@code textureDisplay},
 * {@code itemDisplay} and {@code getDisplay()} from {@code BssItem}, which is the same duplication
 * {@code BssTreat} and {@code BssSpecialItem} already carry, for the same reason: there is no shared
 * item base on this platform to inherit from and inventing one would be a fourth thing to keep in
 * step with the platform's {@code GameObject}.
 *
 * <h2>{@link CountableItem} is the one thing this is NOT, and that is load-bearing</h2>
 *
 * <p>The monolith's {@code ItemModifier.getAmount()} was <b>hardcoded to {@code return 1}</b>, and
 * {@code ItemModifierService} moved a modifier between the player's item map and an equipped item's
 * modifier map by name — never by a stack count. A modifier is a singleton per slot, so
 * {@code SimulatorPlayerInventory.addItem}'s {@code CountableItem} branch (read out of the resolved
 * jar with {@code javap}: {@code quantity = quantity.add(other.getQuantity())}) must never see one.
 *
 * <p>Making it countable would have been the single most destructive thing available in this slice,
 * and silently so: two rolls of one definition — which is the normal case, since a crate grants a
 * fresh roll every time and a player can hold several — would merge into one stack of two, and
 * {@link #getOriginalStats()} holds one {@link Stat} set with one {@link #level}. The merged stack
 * would keep the first roll's numbers and the first roll's level and <em>lose the second entirely</em>.
 * That is why this class does not implement {@link CountableItem} at all and so has no
 * {@code getQuantity()} for {@code addItem} to merge on, and why
 * {@code BssStatItemModifierWiringTest.theModifierIsNotCountable} asserts that rather than leaving it
 * to review. {@code BssEgg} recorded the identical trap for eggs.
 *
 * <h2>{@link #originalStats} is the truth and {@link #getStats()} is derived</h2>
 *
 * <p>Structurally identical to {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet}, and for the
 * same reason: the monolith kept {@code originalStats} unmultiplied and computed
 * {@code originalStats × max(1, STAT_MULTIPLIER^(level-1))} on every read of {@code getStats()}, while
 * {@link dev.matswuuu.simulator.stat.Stat} here has no {@code multiplier} field at all — only
 * {@code getValue()}/{@code setValue(double)} with {@code merge} adding. So the multiplier is applied
 * to the values in {@link #rescale()}, which always recomputes from the originals. Rescaling in place
 * would compound: a level 1 → 5 → 1 cycle would leave the level-1 modifier stronger than it rolled.
 *
 * <p>{@link #rescale()} is therefore idempotent, and so is every path that calls it —
 * {@link StatItemModifierFactory#normalize} runs on every login and again on every reload.
 *
 * <h2>{@link #STAT_MULTIPLIER} is the monolith's, and it is not the amulet's</h2>
 *
 * <p>{@code StatItemModifier.STAT_MULTIPLIER = 1.02F} against {@code Amulet.STAT_MULTIPLIER =
 * 1.01F}, and a modifier at level 250 is worth {@code 1.02^249 ≈ 148&times;} its roll where an amulet
 * at its own (unported) cap is worth far less. Two different curves for two different subsystems, and
 * the {@code float} declaration is reproduced so {@link #levelMultiplier(int)} widens the same
 * constant the monolith widened.
 *
 * <h2>Why it implements {@link IdentifiableGameObject}</h2>
 *
 * <p>Two rolls of {@code red-starshard-common} are two objects with two different stat sets and two
 * different levels, so {@link #getId()} is what tells them apart — and it is what
 * {@link AttachedItemModifiers} stores, because
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory}'s equipment and modifier maps
 * both resolve through name lookups that cannot tell two same-named objects apart. That is the exact
 * limitation {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet} documents as unresolved for the
 * amulet slot; here it is resolved, because the modifier map is new and can carry the UUID from the
 * start. {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet} is the platform-precedent for the
 * interface and {@code PetDocument} for its document.
 *
 * <h2>The name is the definition's, not a random string</h2>
 *
 * <p>The monolith passed {@code RandomStringUtils.random(32, true, true)} into
 * {@code createModifier(name)} and put <em>that</em> on {@code ItemModifier.name}, keeping the
 * definition key in a separate {@code id} field. Inverted here, for
 * {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet}'s reason and with the same forcing
 * argument: {@code getName()} is the key {@code GameObjectService.normalize} resolves a definition
 * with, so a random name there means every modifier missed {@code normalize} on every login —
 * silently, and back as a name with no rarity, no texture and no level cap. Two rolls sharing one
 * name is fine: {@code addItem} does not merge a non-{@code CountableItem}, which is the platform
 * behaviour {@code BssAmuletWiringTest.twoAmuletsOfOneDefinitionMakeTheSlotAmbiguousAndThatIsTheKnownLimit}
 * pins for the amulet and the reason {@link #getId()} exists.
 */
@Data
@EqualsAndHashCode
public class BssStatItemModifier implements GameObject, HasStats, IdentifiableGameObject {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}. The monolith's
     * {@code AbstractItem.TYPE_MAP} entry for {@code StatItemModifier}, verbatim.
     *
     * <p>Like every other type in this family it has no case in the platform's
     * {@code SimulatorPlayerInventory.getSection} switch, so modifiers share the {@code OTHER} section
     * with the tools, the armour, the amulets, the treats and the jellies.
     */
    public static final String TYPE = "stat-modifier";

    /**
     * The monolith's {@code StatItemModifier.STAT_MULTIPLIER}: each level above 1 multiplies every
     * rolled stat by 1.02. Kept as a {@code float} because the monolith declared it as one, and
     * widened to a {@code double} only where it is used — see {@link #levelMultiplier(int)}.
     *
     * <p><b>Not {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet#STAT_MULTIPLIER}.</b> The two
     * subsystems had their own constants (1.02 and 1.01) and the modifier's is the one here.
     */
    public static final float STAT_MULTIPLIER = 1.02F;

    /**
     * This instance's identity, and what tells two rolls of one definition apart. Generated by
     * {@link StatItemModifierFactory#create} and restored by
     * {@link dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument}.
     *
     * <p>Nullable for a hand-built modifier — several tests build one by hand — so it is not
     * validated. A document written before this field existed restores a null and the modifier still
     * grants its buffs; it is simply not addressable by id, and therefore not attachable.
     */
    private UUID id;

    /**
     * The definition's name — {@code red-starshard-common} and so on — which is the monolith's
     * {@code ItemModifier.id} ({@code String.format("%s-%s", name, rarity.toLowerCase())}). Not a
     * random string; see the class comment.
     */
    private String name;

    private String displayName;

    /** The empty string unless something says otherwise; {@code BssItem}'s rule, for its reason. */
    private String description = "";

    private TextureDisplay textureDisplay;
    private BukkitItemDisplay itemDisplay;

    /**
     * The modifier's rarity, and therefore its upgrade cap. <b>Config</b>, so
     * {@link StatItemModifierFactory#normalize} rewrites it from the definition on every login and
     * every reload — the same treatment {@code BssTreat.bond} gets, and for the same reason: a
     * second copy in a save file would disagree with the catalogue the moment a balance changed.
     */
    private ModifierRarity rarity;

    /**
     * The passive abilities this modifier contributes. The monolith's {@code Set<PassiveAbility>},
     * verbatim in type.
     *
     * <h2>The set this javadoc promised, and why a string was not good enough meanwhile</h2>
     *
     * <p>It was a {@code List<String>}, and the javadoc above it ended: <i>"The wave that ports
     * passives turns this into the set."</i> That wave is this one. {@link PassiveAbility} exists with
     * all six of the monolith's constants, so the vocabulary is no longer "a client and a passive
     * subsystem that are not here" — and the cost of leaving it as strings was concrete:
     * {@link #getExtraDescription()} rendered the ids into a tooltip while
     * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants} had no way to match them,
     * so a modifier displaying {@code GATHERING_FLAME} granted nothing, and a typo in
     * {@code configs/modifier.yml} bound without complaint and granted nothing. An id that matches no
     * constant is now a <b>{@code reload()} failure naming the prefix</b>.
     *
     * <p>Its only reader is
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInventory#getEquippedModifierPassiveCounts},
     * which counts them per equipped item and thresholds the count at
     * {@link dev.matswuuu.simulator.beeswarm.passive.PassiveAbilityGrants#PASSIVE_COUNT} — the
     * monolith's {@code EquipableItem.PASSIVE_COUNT}, which was the other half of what needed the enum.
     *
     * <p><b>{@code Set} rather than {@code List}, which is a real difference and not only cosmetic:
     * a single modifier cannot name the same passive twice.</b> It could before, by writing the id
     * twice in {@code modifier.yml}, and that counted twice toward the six. The monolith deduplicated
     * with {@code Set<PassiveAbility>} on the definition; this is the same line of defence one level
     * up, because {@link StatItemModifierFactory#normalize} copies the definition's ids in rather
     * than re-deriving them.
     *
     * <p><b>Persisted</b>, and retyped with the class: {@link
     * dev.matswuuu.simulator.beeswarm.item.modifier.persistent.BssStatItemModifierDocument} writes
     * the value into every stored player's document, so a document written by a build with this field
     * as a list of strings still deserialises — the YAML ids and the constant names are the same
     * strings on the wire — while one holding an id that is not a constant fails to load, loudly,
     * for the player holding it rather than at boot. There is no such document in the wild: the field
     * is only ever written by {@code normalize}, and the only ids {@code modifier.yml} declares are
     * five of the six constants.
     */
    private Set<PassiveAbility> passives = new LinkedHashSet<>();

    /**
     * The upgrade level. {@code 1} is the monolith's initial value
     * ({@code ItemModifier.level = 1} as a field initialiser) and the level at which
     * {@link #levelMultiplier(int)} is exactly 1, so a fresh roll grants precisely what it rolled.
     *
     * <p>Floor 1, as in the monolith: {@code max(1, pow(1.02F, level-1))} meant a level 0 granted
     * exactly what level 1 granted. {@link BssModifierService#upgrade} is what raises it.
     */
    private int level = 1;

    /**
     * {@code System.currentTimeMillis()} at the roll, the monolith's {@code Timestamped}.
     *
     * <p>Nothing in this slice reads it. It is carried because the monolith stamped every modifier at
     * creation and its upgrade modal draws it, and because a field that is dropped is a field a later
     * wave cannot recover. {@code BssAmulet.timeCreated} made the same choice for the same reason.
     */
    private long timeCreated = System.currentTimeMillis();

    /**
     * The rolled, unmultiplied stats — the monolith's {@code originalStats}. The authoritative value;
     * {@link #getStats()} is derived from it by {@link #rescale()}.
     *
     * <p>Persisted, and that is the one place a modifier's document differs from a tool's: the
     * monolith's {@code ItemModifier} was written into the player's {@code Map<String, AbstractItem>}
     * with its whole {@code originalStats} map, because it was rolled and {@code normalize} had no
     * way to reproduce it.
     */
    private List<Stat> originalStats = new ArrayList<>();

    /**
     * The <b>effective</b> stats — {@link #originalStats} scaled by {@link #levelMultiplier(int)} —
     * and what the player's {@code StatProvider} reads.
     *
     * <p>Not persisted, and derived on every {@link #rescale()}. The field has to exist because
     * {@link HasStats#getStats()} returns a {@code Collection<Stat>} and the derived list is what
     * {@code getStatValue} sums and what {@link #getExtraDescription()} renders; without it a rolled
     * modifier's numbers would exist only inside {@code originalStats} and no stat read would ever
     * see them. {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet#getStats()} is the same field
     * with the same reason.
     *
     * <p><b>Must not be written to.</b> {@code @Data} generates the setter, so nothing stops a caller
     * desynchronising the two lists. The supported way to change what a modifier grants is to replace
     * {@link #getOriginalStats()} and call {@link #rescale()}, which is what
     * {@link StatItemModifierFactory} does after the roll and what
     * {@link #setLevel(int)} does after an upgrade.
     */
    private List<Stat> stats = new ArrayList<>();

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

    /**
     * The modifier's tooltip: its level, its rarity, and its rolled stats.
     *
     * <p>The monolith's {@code StatItemModifier.getCharacteristics()} built three groups — level and
     * target rarity, the stats, the passives — each from {@code I18n.of(...)}. This project has no
     * i18n layer, so the interpolation keys are gone and what is left is hardcoded Russian, which is
     * {@link dev.matswuuu.simulator.beeswarm.item.treat.BssTreat}'s convention and its caveat: it is
     * Russian text on a server that may not be, and a text pass owns it.
     *
     * <p>The stat lines are {@code Stat.getWithName()}, so they render as
     * {@code displayName + " " + colour + value} — which is why
     * {@link StatItemModifierFactory#normalize} enriches every rolled stat. A modifier restored from
     * a document between {@code read()} and the next {@code normalize} renders the literal string
     * {@code "null +0.15"}, the same two-line window a restored amulet's buffs are in.
     */
    @Override
    public List<String> getExtraDescription() {
        List<String> characteristics = new ArrayList<>();
        characteristics.add("§7Уровень: §f" + level);
        characteristics.add("§7Редкость: §f"
                + (rarity == null ? "?" : rarity.name()));
        characteristics.addAll(getDisplayStats());
        if (!passives.isEmpty()) {
            // name() and not toString(), so a constant added without a toString override renders the
            // same here as it does in configs/modifier.yml. The monolith passed the enum straight to
            // String.join, which called toString() - and PassiveAbility had none, so it printed
            // "SOUL_ASCENDER" by accident of the default Object.toString format.
            characteristics.add("§7Пассивные: §f" + passives.stream()
                    .map(PassiveAbility::name)
                    .collect(Collectors.joining(", ")));
        }
        return characteristics;
    }

    /**
     * The upgrade cap, from the rarity. {@code ItemModifier.getMaxLevel()} was
     * {@code rarity.getMaxLevel()}, and {@link #rarity} can be null on a modifier built by hand or
     * restored from a document written before the field existed — so this answers
     * {@link ModifierRarity#COMMON}'s cap rather than throwing, on the grounds that a cap is the only
     * safe answer for a thing whose rarity is unknown.
     */
    public int getMaxLevel() {
        return (rarity == null ? ModifierRarity.COMMON : rarity).getMaxLevel();
    }

    /**
     * Recomputes {@link #getStats()} from {@link #getOriginalStats()} scaled by
     * {@link #levelMultiplier(int)}.
     *
     * <p>Idempotent by construction: it clears and rebuilds from the originals every time, so
     * running it twice leaves the same numbers and running it at level 5 after level 3 leaves
     * exactly the level-5 numbers. Every caller goes through here, so there is exactly one place the
     * level is applied.
     *
     * <p>Copies rather than mutating in place, and that is load-bearing: {@code originalStats} and
     * {@code stats} must not alias, or scaling would rewrite the roll and the next rescale would
     * scale the already-scaled values. {@link dev.matswuuu.simulator.beeswarm.item.BssAmulet#rescale()}
     * is the same method on the same problem.
     */
    public void rescale() {
        double multiplier = levelMultiplier(level);
        List<Stat> effective = getStats();
        effective.clear();
        for (Stat original : originalStats) {
            Stat scaled = original.copy();
            scaled.setValue(original.getValue() * multiplier);
            effective.add(scaled);
        }
    }

    /**
     * Sets the level and rescales in one step, which is the only supported way to change it.
     *
     * <p>Floored at 1 because the monolith's multiplier was {@code max(1, 1.02^(level-1))}: a stored
     * level of 0 or -3 granted exactly what level 1 granted.
     *
     * <p><b>{@code @Data} does not generate this</b> — it generates {@code setLevel(int)}, which
     * would change the number and leave the stats alone, which is the bug this method exists to make
     * impossible. {@link BssAmulet#setLevel(int)} is the same method for the same reason.
     */
    public void setLevel(int level) {
        this.level = Math.max(1, level);
        rescale();
    }

    /**
     * {@code max(1, STAT_MULTIPLIER^(level-1))} — the monolith's own expression, with one arithmetic
     * change and the reason for it.
     *
     * <p>{@code StatItemModifier.getStats()} wrote {@code (float) (stat.multipliedValue() *
     * multiplier)} with {@code multiplier} a {@code double} from {@code Math.pow}, so the monolith
     * rounded every stat to a {@code float} <em>after</em> multiplying, and it multiplied
     * {@code Stat.multiplier} rather than {@code getValue()} because the monolith's {@code Stat} had
     * both. Here {@code Stat.getValue()} is a {@code double} and {@code StatRange.random()} already
     * draws from a {@code DoubleRange}, so the multiply stays in {@code double} and nothing is
     * rounded on the way through. The divergence is at most half a {@code float} ulp on one stat's
     * value; rounding it back would buy reproducing a precision the rest of this platform lacks.
     *
     * <p>{@link BssAmulet#levelMultiplier(int)} is the sibling method and takes its own constant.
     */
    public static double levelMultiplier(int level) {
        return Math.max(1, Math.pow(STAT_MULTIPLIER, level - 1));
    }

}
