package dev.matswuuu.simulator.beeswarm.item.modifier.persistent;

import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity;
import dev.matswuuu.simulator.game.persistent.IdentifiableGameObjectDocument;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * The persisted form of a {@link BssStatItemModifier}: its identity, its rarity, its level, when it
 * was rolled and <b>the stats it rolled</b>.
 *
 * <p>The second document in this family to persist stats, and for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.item.persistent.BssAmuletDocument} gives: the buffs were
 * rolled, out of the definition's {@link dev.matswuuu.simulator.stat.range.StatRangeSet}, once, and
 * {@code normalize} must not repeat the roll. So:
 *
 * <ul>
 *   <li><b>{@code originalStats} cannot be left out.</b> Unlike a tool's, they are not recoverable
 *       from the config, and {@code StatItemModifierFactory.normalize} deliberately does not refill
 *       them — a document without them restores a modifier that grants nothing, permanently.</li>
 *   <li><b>They are the <em>unscaled</em> values</b>, which is what makes
 *       {@link BssStatItemModifier#setLevel(int)} reversible: level 1 → 5 → 1 returns the modifier to
 *       exactly what it rolled. Storing the scaled list would compound on every cycle.</li>
 *   <li><b>{@code stats} is not stored.</b> It is {@code rescale()}'s output and a second copy would
 *       disagree with {@code originalStats} the moment a level changed.</li>
 * </ul>
 *
 * <p>Extends the platform's {@link IdentifiableGameObjectDocument} — {@code PetDocument}'s base —
 * for the {@code UUID id}, which is what
 * {@link dev.matswuuu.simulator.beeswarm.item.modifier.AttachedItemModifiers} stores and what tells
 * two rolls of one definition apart. Without it the modifier map would be name-keyed and ambiguous.
 *
 * <h2>{@code rarity} is stored even though it is config</h2>
 *
 * <p>It is config, and {@link dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierFactory#normalize}
 * overwrites it on the next login, so storing it is redundant. It is stored anyway because the
 * monolith stored it — {@code EquipableItem}'s JSON went through {@code GlobalSerializers} on the
 * whole object, so {@code rarity} and {@code level} were both written — and because a redundant field
 * that is <b>overwritten rather than trusted</b> costs one enum name per stored modifier and buys a
 * save file that is readable on its own. {@code BssTreatDocument} takes the opposite decision for
 * {@code bond}, where nothing overwrites nothing and the two copies could disagree; here they cannot.
 *
 * <p><b>A stored {@code rarity} that {@code normalize} then overwrites is the only place a balance
 * change reaches a saved modifier</b>, which is what makes it worth persisting: raising a cap in
 * {@code modifier.yml} changes {@code getMaxLevel()} for every stored modifier on the next login,
 * with no data migration.
 *
 * <h2>Two registrations, and both are silent when missing</h2>
 *
 * <p>This class in {@code GameObjectDocument.REGISTRY}, and {@code BssStatItemModifier.TYPE →
 * BssStatItemModifier.class} in {@code GameObject.REGISTRY} — which {@code from} reads first, to
 * learn the type string, and where a missing entry answers {@code null} rather than throwing.
 * Nothing throws at boot: the first player's save throws {@code "Unknown object type: stat-modifier"},
 * on a live server, with a green build and a booted plugin.
 *
 * <p>A third registration lives elsewhere: {@code new NamedType(BssStatItemModifierDocument.class,
 * BssStatItemModifier.TYPE)} on the plugin's {@code ObjectMapper}, plus the platform's own
 * {@code FlatStatDocument}/{@code PercentStatDocument} entries that {@code originalStats} needs.
 * {@code GameObjectDocument.REGISTRY} covers the write direction and Jackson's
 * {@code @JsonTypeInfo} covers the read direction, and neither implies the other.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssStatItemModifierDocument extends IdentifiableGameObjectDocument<BssStatItemModifier> {

    /**
     * The modifier's rarity. Stored and then overwritten by {@code normalize}; see the class comment
     * for why both are true.
     *
     * <p>Nullable for a document written before this field existed, and
     * {@link BssStatItemModifier#getMaxLevel()} answers {@link ModifierRarity#COMMON}'s cap rather
     * than throwing — see that method.
     */
    private ModifierRarity rarity;

    /** The upgrade level. Persisted because it is the only thing that scales the stats. */
    private int level = 1;

    /** {@code System.currentTimeMillis()} at the roll, the monolith's {@code Timestamped}. */
    private long timeCreated;

    /**
     * The rolled, unmultiplied stats. Nullable only for a document written before this field existed;
     * {@link #bind} turns a null into an empty list rather than leaving the player holding a modifier
     * whose {@code getOriginalStats()} is null and whose {@code rescale()} would NPE on the next
     * login.
     */
    private List<StatDocument<?>> originalStats;

    @Override
    protected BssStatItemModifier read() {
        return new BssStatItemModifier();
    }

    @Override
    protected void write(BssStatItemModifier modifier) {
        // super.write() FIRST: IdentifiableGameObjectDocument.write is what puts the name and the UUID
        // on the document, and overriding without delegating to it loses both silently.
        super.write(modifier);
        setRarity(modifier.getRarity());
        setLevel(modifier.getLevel());
        setTimeCreated(modifier.getTimeCreated());
        // StatDocument.from is generic in the stat, so the stream's inferred type is
        // List<StatDocument<Stat>>; the wildcard in the field's type is what the platform's
        // PetDocument stores too, and the cast is confined to this one line.
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<StatDocument<?>> documents = (List) modifier.getOriginalStats().stream()
                .map(StatDocument::from)
                .toList();
        setOriginalStats(documents);
        // `stats` is deliberately absent: it is rescale()'s output and would be a second copy of
        // every number on the modifier, disagreeing with originalStats the moment a level changed.
    }

    @Override
    protected void bind(BssStatItemModifier modifier) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read().
        modifier.setId(getId());
        modifier.setName(getName());
        modifier.setRarity(getRarity());
        modifier.setTimeCreated(getTimeCreated());
        List<StatDocument<?>> stored = originalStats == null ? List.of() : originalStats;
        modifier.getOriginalStats().clear();
        stored.forEach(document -> modifier.getOriginalStats().add(StatDocument.to(document)));
        // setLevel last, and through the setter rather than the field, because it rescales: a
        // document that restored the level without rescaling would hand back a modifier granting its
        // ORIGINAL numbers under a level 5 label, which reads on the stat screen as an upgrade that
        // did nothing. The list is also still un-enriched - StatDocument stores a name and a value
        // and no displayName - so the effective stats render as "null +0.15" until
        // SimulatorPlayerInitializer.initializeData's normalize sweep runs
        // StatItemModifierFactory.normalize. That is the same two-line window a restored amulet's
        // buffs are in, and for the same reason.
        modifier.setLevel(getLevel());
    }

}
