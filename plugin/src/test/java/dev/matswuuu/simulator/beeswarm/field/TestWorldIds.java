package dev.matswuuu.simulator.beeswarm.field;

import org.bukkit.World;

import java.util.HashMap;
import java.util.Map;

/**
 * The {@link WorldIds} tables this module's tests resolve Bukkit worlds with.
 *
 * <h2>Why the seam exists in tests at all</h2>
 *
 * <p>A {@link FieldService} keys its flower map on {@link FieldPosition}, whose world is a
 * {@link dev.matswuuu.simulator.world.SimulatorWorld} id. A test that asks a question about a Bukkit
 * {@link org.bukkit.Location} therefore has to say what that location's world is <em>called</em> —
 * and until it did, the only way the assertions passed was by building the field's
 * {@link FieldArea} from the very same literal the mocked {@link World#getName()} returned. That
 * made the two conventions equal by construction and so proved nothing: it is exactly the situation
 * the real server is never in, where {@code configs/field.yml} says {@code world: 'apiary'} and
 * Bukkit calls the loaded directory something else.
 *
 * <p>So every test states its table. {@link #NAMED} is the common one — "the Bukkit world called X
 * is the platform world X" — and {@link #builder()} is for the tests that need the two to differ,
 * which is the only way to prove the lookup goes through the translation at all.
 */
public final class TestWorldIds {

    /**
     * The coinciding table: a Bukkit world answers with its own {@link World#getName()}.
     *
     * <p><b>This is a table, not the convention.</b> The convention is "the answer is a
     * {@code SimulatorWorld} id"; this table happens to choose ids that read like Bukkit names
     * because most of these tests do not care what a world is called, only that two of them differ.
     * {@link FieldServiceTest} is the test that pins the convention, and it does not use this.
     *
     * <p>A null world is {@code null}, matching {@link WorldIds#idOf}'s contract.
     */
    public static final WorldIds NAMED = world -> world == null ? null : world.getName();

    private TestWorldIds() {
    }

    /**
     * A table over explicit {@code Bukkit world -> platform id} pairs, for a test whose two
     * conventions must not coincide.
     *
     * <p>A world the builder was not told about answers {@code null}, which is the "not a world this
     * platform manages" answer {@link FieldService} reports as "no flower here" — so a test can
     * leave a world out on purpose.
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Collects the pairs for {@link #builder()}. Not thread-safe, and never shared. */
    public static final class Builder {

        private final Map<World, String> ids = new HashMap<>();

        private Builder() {
        }

        /** The platform id of {@code world}. */
        public Builder id(World world, String id) {
            this.ids.put(world, id);
            return this;
        }

        /** The table itself. */
        public WorldIds build() {
            Map<World, String> copy = Map.copyOf(this.ids);
            return world -> world == null ? null : copy.get(world);
        }
    }
}