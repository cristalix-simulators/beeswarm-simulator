package dev.matswuuu.simulator.beeswarm.item.persistent;

import dev.matswuuu.simulator.beeswarm.item.AmuletKind;
import dev.matswuuu.simulator.beeswarm.item.BssAmulet;
import dev.matswuuu.simulator.game.persistent.IdentifiableGameObjectDocument;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.persistent.StatDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * The persisted form of a {@link BssAmulet}: its identity, its kind, its level, when it was rolled
 * and <b>the buffs it rolled</b>.
 *
 * <p>A third document class rather than a third subtype of {@link BssItemDocument}, for the reason
 * {@link BssArmorDocument} gives: {@code GameObjectDocument<T>} is typed, and a mask is not a tool.
 * The platform already has one document per game object ({@code AuraDocument}, {@code PetDocument},
 * {@code StatBoosterItemDocument}) and so does this family.
 *
 * <p>It extends the platform's {@link IdentifiableGameObjectDocument}, which is {@code PetDocument}'s
 * own base and contributes the {@code UUID id} — the one thing {@link BssAmulet} has that a tool does
 * not, and the reason it exists.
 *
 * <h2>The one field no other item's document has, and why it cannot be left out</h2>
 *
 * <p>{@code originalStats}. {@link BssItemDocument}'s argument is that a tool's buffs are config, so
 * persisting them would give a save file a second copy of the balance numbers; {@code BssArmorDocument}
 * keeps the slot because a restored one would otherwise be null. An amulet's buffs are neither:
 * <b>they were rolled</b>, out of {@link dev.matswuuu.simulator.beeswarm.item.AmuletDefinition}'s
 * ranges, once, at generation. So:
 *
 * <ul>
 *   <li>They cannot be left out. {@code SimulatorPlayerInitializer.initializeData} normalises every
 *       inventory object on login, and the tool's factory refills a tool's stats from the config —
 *       but this factory deliberately does not touch the values, because re-rolling on every login
 *       would change a player's amulet while they are wearing it. A document without them restores
 *       an amulet that grants nothing, permanently.</li>
 *   <li>They are the <em>unscaled</em> values, which is what makes an upgrade possible:
 *       {@link BssAmulet#setLevel(int)} rescales from the roll, so level 1 → 5 → 1 returns the
 *       amulet to exactly what it rolled. Storing the scaled list would compound on every cycle.</li>
 *   <li>{@code stats} is <b>not</b> stored. It is derived, and the two would disagree the moment a
 *       level changed.</li>
 * </ul>
 *
 * <p>{@link StatDocument} is the platform's own polymorphic wrapper for a {@code Stat}, with its own
 * {@code @JsonTypeInfo} and {@code REGISTRY} — {@code PetDocument} stores its stats the same way. A
 * {@code List} rather than the platform's {@code Set} because the roll's order is the order the
 * buffs were drawn and a {@code Set} would throw it away for no benefit; {@code getDisplayStats()}
 * sorts for display regardless.
 *
 * <h2>Two registrations, and both are silent when missing</h2>
 *
 * <p>This class in {@code GameObjectDocument.REGISTRY}, and {@code BssAmulet.TYPE → BssAmulet.class}
 * in {@code GameObject.REGISTRY} — which {@code from} reads first, to learn the type string, and
 * where a missing entry answers {@code null} rather than throwing. Nothing throws at boot: the first
 * player's save throws {@code "Unknown object type: amulet"}, on a live server, with a green build and
 * a booted plugin. {@code BeeSwarmSimulatorModule.registerBeans()} does both, in that order, and
 * {@code BssAmuletWiringTest} removes each in turn to prove what it costs.
 *
 * <p>A third registration lives elsewhere: {@code new NamedType(BssAmuletDocument.class,
 * BssAmulet.TYPE)} on the plugin's {@code ObjectMapper}, plus the platform's own
 * {@code FlatStatDocument}/{@code PercentStatDocument} entries that the {@code originalStats} list
 * needs. {@code GameObjectDocument.REGISTRY} covers the write direction and Jackson's
 * {@code @JsonTypeInfo} covers the read direction, and neither implies the other.
 *
 * <p>{@code super.write} first, for {@link BssArmorDocument}'s reason: it is what puts the name on
 * the document, and an override that does not delegate to it serialises fine and reads back as
 * {@code null} for every field.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BssAmuletDocument extends IdentifiableGameObjectDocument<BssAmulet> {

    /**
     * Stored separately from {@code name} rather than folded into it, so an entry whose kind is
     * unparseable fails one field's binding with a message that names the field. It is the
     * generation subsystem's discriminator — {@link AmuletKind} — and a stored amulet without it
     * could not be found by "the equipped amulet of kind X".
     */
    private AmuletKind kind;

    /** The upgrade level. Persisted because it is the only thing that scales the buffs. */
    private int level = 1;

    /** {@code System.currentTimeMillis()} at the roll, the monolith's {@code Timestamped}. */
    private long timeCreated;

    /**
     * The rolled, unmultiplied buffs. Nullable only for a document written before this field existed;
     * {@link #bind} turns a null into an empty list rather than leaving the player wearing an amulet
     * whose {@code getOriginalStats()} is null and whose {@code rescale()} would NPE on the next
     * login.
     */
    private List<StatDocument<?>> originalStats;

    @Override
    protected BssAmulet read() {
        return new BssAmulet();
    }

    @Override
    protected void write(BssAmulet amulet) {
        // super.write() FIRST: IdentifiableGameObjectDocument.write is what puts the name and the
        // UUID on the document, and overriding without delegating to it loses both silently.
        super.write(amulet);
        setKind(amulet.getKind());
        setLevel(amulet.getLevel());
        setTimeCreated(amulet.getTimeCreated());
        // StatDocument.from is generic in the stat, so the stream's inferred type is
        // List<StatDocument<Stat>>; the wildcard in the field's type is what the platform's
        // PetDocument stores too, and the cast is confined to this one line.
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<StatDocument<?>> documents = (List) amulet.getOriginalStats().stream()
                .map(StatDocument::from)
                .toList();
        setOriginalStats(documents);
        // `stats` is deliberately absent: it is BssAmulet.rescale()'s output and would be a second
        // copy of every number on the amulet, disagreeing with originalStats the moment a level
        // changed. AmuletItemFactory.normalize rebuilds it on the next login, or BssEquipment.equip
        // rebuilds it the moment the amulet is equipped.
    }

    @Override
    protected void bind(BssAmulet amulet) {
        // GameObjectDocument.to() calls read() then bind(), which is why the object is constructed
        // empty rather than being populated in read().
        amulet.setId(getId());
        amulet.setName(getName());
        amulet.setKind(getKind());
        amulet.setTimeCreated(getTimeCreated());
        List<StatDocument<?>> stored = originalStats == null ? List.of() : originalStats;
        amulet.getOriginalStats().clear();
        stored.forEach(document -> amulet.getOriginalStats().add(StatDocument.to(document)));
        // setLevel last, and through the setter rather than the field, because it rescales: a
        // document that restored the level without rescaling would hand back an amulet granting its
        // ORIGINAL numbers under a level 5 label, which reads on the stat screen as an upgrade that
        // did nothing. The list is also still un-enriched - StatDocument stores a name and a value
        // and no displayName - so the effective stats render as "null +0.15" until
        // SimulatorPlayerInitializer.initializeData's normalize sweep, or an equip, runs
        // AmuletItemFactory.normalize. That is the same two-line window a restored tool's buffs are
        // in, and for the same reason.
        amulet.setLevel(getLevel());
    }

}
