package dev.matswuuu.simulator.beeswarm.structure;

import dev.matswuuu.simulator.beeswarm.structure.booster.BoosterStructure;

import java.util.Objects;

/**
 * A world-placed NPC with a press rule. The monolith's {@code dev.matswuuu.beeswarm.structure.Structure},
 * with its five {@code protected final} fields and nothing else — no behaviour at all, in the
 * monolith or here.
 *
 * <h2>What changed, and it is the whole point of this class</h2>
 *
 * <p><b>{@code Location location} became {@code String point}.</b> The monolith's
 * {@code LocationDeserializer} turned the config's {@code location: "booster-red"} — a bare map
 * point <em>name</em>, not coordinates — into a Bukkit {@code Location} by calling
 * {@code GameWorldService.getUniquePointLocation(name)}, and {@code getLocation()} had exactly one
 * reader in the entire monolith: the NPC's placement, at {@code StructureService} line 64. Nothing
 * compared a structure's world to anything.
 *
 * <p>So the world was never <em>identity</em> here; it was a coordinate triple. This class carries
 * the name the config actually declared and nothing resolves it, which means:
 *
 * <ul>
 *   <li><b>this class holds no world at all</b>, so it never had to answer the world-identity
 *       question the other four slices each met. That question is settled now —
 *       {@code FieldPosition.world} is a {@link dev.matswuuu.simulator.world.SimulatorWorld} id,
 *       and {@link StructurePlacements.StructurePlacement#worldId()} already carried one — but a
 *       class that compares nothing still needs no world;</li>
 *   <li>a structure with a point no world declares is still a registered structure with a working
 *       cooldown, rather than a {@code null} {@code Location} that would throw at boot — see
 *       {@link StructurePlacements};</li>
 *   <li>and {@link BoosterStructure} and the other rules never needed a location in the first
 *       place, which is what let them port at all.</li>
 * </ul>
 *
 * <p>See {@link StructurePlacements} for how a name becomes coordinates, and
 * {@link StructureNpcPlacer} for the one place a Bukkit {@code Location} still exists.
 *
 * <h2>Two subclasses and four of these</h2>
 *
 * <p>{@link BoosterStructure} exists because the booster has a colour, and the colour is what its
 * rule reads; {@link dev.matswuuu.simulator.beeswarm.structure.dispenser.DispenserStructure} exists
 * because the dispenser has an item table, and the table is what its rule hands to the platform's
 * reward service. The other four kinds have no per-kind state this slice can use, so they are plain
 * instances of this class with a different {@link #getType()}: the blender carries fifteen recipes and
 * none has a reader here (its whole press path was client payloads — see
 * {@link StructureService}). The monolith needed six subclasses only because it instantiated them
 * reflectively.
 */
public class Structure {

    private final StructureType type;
    private final String id;
    private final String point;
    private final long cooldownMillis;

    public Structure(StructureType type, String id, String point, long cooldownMillis) {
        this.type = Objects.requireNonNull(type, "type");
        this.id = Objects.requireNonNull(id, "id");
        this.point = Objects.requireNonNull(point, "point");
        this.cooldownMillis = cooldownMillis;
    }

    /** Which kind of structure this is, and the monolith's {@code Structure.name}. */
    public final StructureType getType() {
        return this.type;
    }

    /**
     * The monolith's {@code Structure.name} — the family key every instance of a kind shares.
     *
     * <p>Not a field: the monolith hardcoded it in each {@code super(...)} call and read it from
     * nowhere in YAML, so it is {@link StructureType#getName()} here and a config entry cannot
     * disagree with its own kind.
     */
    public final String getName() {
        return this.type.getName();
    }

    /**
     * This instance's key: the NPC skin stem, the cooldown-map key, and the registry key.
     *
     * <p>The monolith's {@code id}, and {@code booster-red} / {@code instant-converter-1} /
     * {@code ant-pass-dispenser} for the nine instances that declared one. Two kinds declared no id
     * in YAML — the ant accessor and the blender — because their constructors hardcoded it equal to
     * the name; {@code structure.yml} states both explicitly rather than leaving a default to
     * guess at.
     */
    public final String getId() {
        return this.id;
    }

    /**
     * The map point the NPC stands on, by name. The monolith's {@code location:}, which was this
     * string before {@code LocationDeserializer} turned it into coordinates.
     */
    public final String getPoint() {
        return this.point;
    }

    /** How long after a press this structure refuses another, in milliseconds. */
    public final long getCooldownMillis() {
        return this.cooldownMillis;
    }

    @Override
    public String toString() {
        return "Structure[" + getName() + "/" + this.id + " @ " + this.point + "]";
    }
}