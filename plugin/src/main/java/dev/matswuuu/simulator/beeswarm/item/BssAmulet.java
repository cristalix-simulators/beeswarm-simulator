package dev.matswuuu.simulator.beeswarm.item;

import dev.matswuuu.simulator.game.IdentifiableGameObject;
import dev.matswuuu.simulator.stat.Stat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * An amulet: the monolith's {@code Amulet}, which was an {@code EquipableItem} plus a
 * {@code String id}, a {@code Map<String, Stat> originalStats}, an {@code int level} and a
 * {@code long timeCreated} — the only item in the family with per-instance state that is not
 * config.
 *
 * <h2>Why it implements {@link IdentifiableGameObject} and the tool and armour do not</h2>
 *
 * <p>Two players holding the {@code scooper} hold the same tool, and two holding the
 * {@code bronze-shell-amulet} do not: theirs were rolled separately, from separate ranges, and can
 * be at different levels. That is what the platform's {@code IdentifiableGameObject} is for, and it
 * buys a lookup the name cannot: {@code SimulatorPlayerInventory.getItem(UUID)} finds exactly this
 * one among a player's amulets, where {@code getItem(String name)} returns whichever the multimap
 * yields first. {@code Pet} is the platform's own precedent, and so is
 * {@code IdentifiableGameObjectDocument}.
 *
 * <p><b>The monolith put the UUID in {@code name} and the definition name in {@code id}; this is
 * the other way round, and it has to be.</b> {@code AmuletService.generate} did
 * {@code amulet.setName(UUID.randomUUID().toString())}, and on this platform
 * {@code getName()} is the key {@code GameObjectService.normalize} resolves a definition with —
 * so a UUID there would mean every amulet missed {@code normalize} on every login, silently, and
 * came back as a name with no display name, no kind and no buffs. {@link #getId()} is the instance
 * identity and {@link #getName()} is the catalogue key, which is what {@link BssTool} and
 * {@link BssArmor} already mean by it.
 *
 * <h2>{@link #originalStats} is the truth and {@link #getStats()} is derived</h2>
 *
 * <p>The monolith kept {@code originalStats} unmultiplied and computed
 * {@code originalStats × max(1, 1.01^(level-1))} on every read of {@code getStats()}. This platform
 * has one canonical stat model — a list of {@link Stat}s summed through the one
 * {@code StatProvider} {@code BeeSwarmPlayer} registers — and {@code dev.matswuuu.simulator.stat.Stat}
 * has no {@code multiplier} field at all: only {@code getValue()} and {@code setValue(double)}, with
 * {@code merge} adding. So the multiplier cannot live on the stat and is applied to the values
 * instead, in {@link #rescale()}, which always recomputes {@link BssItem#getStats()} from
 * {@link #getOriginalStats()}. That is why the two lists exist here and not just one:
 *
 * <ul>
 *   <li>{@code stats} is what the provider reads and what {@code HasStats.getDisplayStats()}
 *       renders, so it must hold the <b>effective</b> (level-scaled) numbers.</li>
 *   <li>{@code originalStats} is the rolled values, persisted by
 *       {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument}, so an upgrade
 *       can rescale from the roll rather than from the last scale. Rescaling in place instead
 *       would compound: a level 1 → 5 → 1 cycle would leave the level-1 amulet stronger than it
 *       started.</li>
 * </ul>
 *
 * <p>{@link #rescale()} is therefore <b>idempotent, and so is every path that calls it</b> —
 * {@code AmuletItemFactory.normalize} runs on every login and again on every reload, and both
 * recompute from the originals rather than multiplying what is already there. A value is never
 * scaled twice.
 *
 * <p><b>{@link #getStats()} must not be written to.</b> {@code @Data} generates the setter, so
 * nothing stops a caller desynchronising the two lists; the correct way to change what an amulet
 * grants is to set {@link #getOriginalStats()} and call {@link #rescale()}, which is what
 * {@code AmuletItemFactory} does after the roll replaces the originals.
 *
 * <h2>{@link #STAT_MULTIPLIER} is the monolith's, and so is what it was applied to</h2>
 *
 * <p>{@code Amulet.STAT_MULTIPLIER = 1.01F}, and {@code Amulet.getStats()} computed
 * {@code max(1, pow(1.01F, level - 1))} and multiplied every stat's <b>multiplier</b> — the
 * monolith's {@code Stat.multiplier}, a field that defaults to 1 and clamps at 1, so an amulet at
 * level 1 granted exactly its rolled values and every level above that granted 1% more each. The
 * port applies the same factor to the same numbers; see {@link #levelMultiplier(int)} for why the
 * arithmetic is in doubles on this side.
 *
 * <h2>The cost of one worn amulet</h2>
 *
 * <p>The monolith's six amulet {@code EquipmentKey}s meant six worn amulets, one per kind; here
 * there is one {@link EquipmentSlot#AMULET}, so a player wears one amulet and
 * {@link BssEquipment#equip} replaces it. Swapping amulets is therefore an equip, which is what the
 * monolith's {@code ChangeAmuletsPayload} did anyway — it swapped the {@code AmuletMap.current}
 * entry for the kind. What is genuinely lost is wearing two kinds at once, and that is a balance
 * decision rather than a modelling one; {@code configs/amulet.yml} says so where a reader who
 * cares will find it.
 *
 * <p><b>And the one thing this shape cannot yet do:</b> {@code BeeSwarmPlayerDocument.equipment}
 * is a {@code Map<EquipmentSlot, String>} and resolves through
 * {@code SimulatorPlayerInventory.getItem(String name)}, so with two amulets of the <em>same</em>
 * definition in one inventory the slot resolves to whichever the multimap yields first. The UUID
 * is stored and persisted and addressable through {@code getItem(UUID)}, but the equipment map does
 * not carry it. That is a data-model limit inherited from the monolith's name-valued map, it is
 * pinned by {@code BssAmuletWiringTest}, and the stash/upgrade wave is where it gets answered —
 * see the task report.
 *
 * @see AmuletDefinition
 * @see AmuletItemFactory
 * @see AmuletKind
 */
@ToString(callSuper = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class BssAmulet extends BssItem implements IdentifiableGameObject {

    /**
     * The {@code GameObject} type string, and the key this class is registered under in both
     * {@code GameObject.REGISTRY} and {@code GameObjectDocument.REGISTRY}. The monolith's
     * {@code AmuletConfiguration.amuletItemProvider} wrote {@code "amulet"} into its
     * {@code ItemProvider} JSON, so this is that string verbatim.
     *
     * <p>Like {@link BssTool#TYPE} and {@link BssArmor#TYPE} it has no case in the platform's
     * {@code SimulatorPlayerInventory.getSection} switch, so amulets share the {@code OTHER}
     * section with tools and armour — deliberately, since adding a section means editing
     * simulator-core and a section buys nothing a type filter does not.
     */
    public static final String TYPE = "amulet";

    /**
     * The monolith's {@code Amulet.STAT_MULTIPLIER}: each level above 1 multiplies every buff by
     * 1.01. Kept as a {@code float} because the monolith declared it as one, and widened to a
     * {@code double} only where it is used — see {@link #levelMultiplier(int)}.
     */
    public static final float STAT_MULTIPLIER = 1.01F;

    /**
     * This instance's identity, and the thing that makes two {@code bronze-shell-amulet}s different
     * objects. Generated by {@link AmuletItemFactory#create} and restored by
     * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument}.
     *
     * <p>Nullable for a hand-built amulet — {@code BssEquipmentTest} builds tools by hand and the
     * amulet tests build them the same way — which is why it is not validated here. A document
     * written before this field existed restores a null and the amulet still grants its buffs; it
     * is simply not addressable by id.
     */
    private UUID id;

    /** Which of the five monolith amulet families this is. See {@link AmuletKind}. */
    private AmuletKind kind;

    /**
     * The upgrade level. {@code 1} is the monolith's initial value
     * ({@code amulet.setLevel(1)} in {@code AmuletService.generate}) and the level at which
     * {@link #levelMultiplier(int)} is exactly 1, so a fresh amulet grants precisely what it rolled.
     *
     * <p>Floor 1, as in the monolith: {@code Amulet.getStats()} took
     * {@code max(1, pow(1.01F, level - 1))}, so a level 0 or a negative one was worth exactly one.
     * A level is a balance question the upgrade subsystem settles, and nothing in this slice raises
     * it — see {@code configs/amulet.yml}.
     */
    private int level = 1;

    /**
     * The monolith's {@code Timestamped.getTimeCreated()}, in {@code System.currentTimeMillis()}.
     *
     * <p>Nothing in this slice reads it. It is carried because the monolith stamped every amulet
     * at creation and the upgrade UI shows it, and because a field that is dropped is a field a
     * later wave cannot recover: {@code AmuletService.generate} had no other record of when a roll
     * happened. {@code bee.BeeEntry} made the same choice for the same reason and documents it.
     */
    private long timeCreated = System.currentTimeMillis();

    /**
     * Fixed, and the only value an amulet's {@link #getSlot()} can take. Final so {@code @Data}
     * generates no setter, for {@link BssTool}'s reason: an amulet <em>is</em> the amulet slot, and
     * the part of the monolith's {@code part} that varied — {@code ANT_AMULET} through
     * {@code STAR_AMULET} — is {@link #kind}, which is data. Unlike {@link BssArmor}'s slot this is
     * <b>not</b> persisted by the document: a compile-time constant cannot go missing, so there is
     * nothing to restore.
     */
    private final EquipmentSlot slot = EquipmentSlot.AMULET;

    /**
     * The rolled, unmultiplied buffs — the monolith's {@code originalStats}. The authoritative
     * value; {@link BssItem#getStats()} is derived from it by {@link #rescale()}.
     *
     * <p>Persisted, and that is the one place an amulet's document differs from a tool's. A tool's
     * buffs are config, so its document stores the name alone; an amulet's buffs were rolled, so a
     * document that stored only the name would come back as an amulet that grants nothing — and
     * {@code normalize} cannot refill it, because the roll is a dice roll and re-running it on
     * every login would reroll every player's inventory.
     */
    private List<Stat> originalStats = new ArrayList<>();

    /**
     * Recomputes {@link BssItem#getStats()} from {@link #getOriginalStats()} scaled by
     * {@link #levelMultiplier(int)}.
     *
     * <p>Idempotent by construction: it clears and rebuilds from the originals every time, so
     * running it twice leaves the same numbers and running it at level 5 after level 3 leaves
     * exactly the level-5 numbers. Every caller — {@link AmuletItemFactory#normalize},
     * {@link #setLevel(int)}, and the wave that rolls a fresh amulet — goes through here, so there
     * is exactly one place the level is applied.
     *
     * <p>Copies rather than mutating in place, and that is load-bearing: {@code originalStats} and
     * {@code stats} must not alias, or scaling would rewrite the roll and the next rescale would
     * scale the already-scaled values.
     */
    public void rescale() {
        double multiplier = levelMultiplier(level);
        // getStats(), not the field: BssItem's `stats` is private and @Data only generates the
        // accessor, so a subclass reads the live list the same way every other reader does.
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
     * <p>Floored at 1 because the monolith's multiplier was {@code max(1, 1.01^(level-1))}: a
     * stored level of 0 or -3 granted exactly what level 1 granted, and this reproduces that rather
     * than silently granting a fraction of a roll.
     *
     * <p><b>{@code @Data} does not generate this</b> — it generates {@code setLevel(int)}, which
     * would change the number and leave the buffs alone, which is the bug this method exists to
     * make impossible.
     */
    public void setLevel(int level) {
        this.level = Math.max(1, level);
        rescale();
    }

    /**
     * {@code max(1, STAT_MULTIPLIER^(level-1))} — the monolith's own expression, with one
     * arithmetic change and the reason for it.
     *
     * <p>{@code Amulet.getStats()} wrote {@code (float) (stat.getMultiplier() * multiplier)} with
     * {@code multiplier} a {@code double} from {@code Math.pow}, so the monolith rounded every
     * buff to a {@code float} <em>after</em> multiplying. {@code Stat.getValue()} is a
     * {@code double} here, and {@code StatRange.random()} already draws from a {@code DoubleRange},
     * so the multiply stays in {@code double} and nothing is rounded on the way through. The
     * divergence is at most half a {@code float} ulp on one stat's value, and rounding it back
     * would buy reproducing a precision the rest of this platform does not have.
     */
    public static double levelMultiplier(int level) {
        return Math.max(1, Math.pow(STAT_MULTIPLIER, level - 1));
    }

}
