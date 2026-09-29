package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.TimeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.EnumMap;
import java.util.Map;

/**
 * One flower: how much pollen it currently holds, what colour that pollen is, and which temporary
 * effects are on it.
 *
 * <h2>The value is the flower, not the block</h2>
 *
 * <p>The monolith stored the growth stage as the block's <em>raw data</em> and read it back off the
 * world. This stores a {@code double} in {@code [0, MAX_VALUE]} instead, which is what makes the
 * whole class unit-testable without a server. Three consequences, all deliberate:
 *
 * <ul>
 *   <li>{@link #hasFlower()} is {@code value > 0}, not a block-type comparison. The monolith read
 *       {@code getType() != AIR}; that is the same predicate, held in a field.</li>
 *   <li>{@link #increase(double)} and {@link #decrease(double)} take an <em>amount</em> and clamp.
 *       The monolith advanced and retreated whole block-data stages.</li>
 *   <li>Nothing here writes to a block. Rendering a flower is the mod's job and is Wave 3; see
 *       "What is not here" below.</li>
 * </ul>
 *
 * <h2>Why the ceiling is the whole point</h2>
 *
 * <p>{@link #MAX_VALUE} is a hard cap and {@link #increase(double)} enforces it. The monolith
 * could not overflow because it was writing one of three block-data values; here it can, because
 * the value is unbounded arithmetic. An infinite flower field that regrows without a ceiling
 * accumulates pollen without limit and the economy has nothing left to be scarce about. This is
 * the one place where a faithful-looking port of the monolith's logic is a bug, and
 * {@code FlowerBlockTest.increaseAddsUpToMax} is the pin.
 *
 * <p>{@link InfinitiveFlowerBlock} is capped here too. It is "infinite" because collection does not
 * take from it — the monolith's {@code decrease} no-op — not because its regrowth is unbounded.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li>Block mutation. The monolith's builder wrote the flower's type and raw data onto the world
 *       block, which is how the growth stage was visible at all. On this platform the torchflower
 *       ({@code 3154}) has no {@code org.bukkit.Material} at all — see
 *       {@link dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController#POLLEN_ID} — so
 *       there is no {@code Material} to set a block to. Wave 3's visual layer owns this.</li>
 *   <li>{@code getFlowerData()}, {@code addUnderBlockState}, {@code removeUnderBlockState}: the
 *       same block-state stack, and only meaningful alongside the above.</li>
 *   <li>The WET and ICE period adjustments in {@code getNextIncrease()}, and with them the
 *       {@code -1} "never regrows" sentinel. Both come from the sprinkler and freeze abilities.</li>
 * </ul>
 */
@Getter
public class FlowerBlock {

    /**
     * The most pollen one flower can hold, and the ceiling {@link #increase(double)} clamps to.
     *
     * <p>Not a tuning value to be raised: see the class comment.
     */
    public static final double MAX_VALUE = 100.0;

    /**
     * How many growth stages a flower has, verbatim from the monolith — each flower colour had
     * three block-data ids, one per stage, and {@code field.yml}'s {@code value} capped the stage
     * index at 2.
     *
     * <p>Used to turn a configured stage index into a starting value; see
     * {@link #valueForStage(int)}.
     */
    public static final int STAGES = 3;

    /** How long a flower waits between regrowth steps, verbatim from the monolith. */
    public static final long INCREASE_PERIOD = 10_000L;

    /** The field this flower belongs to, by name — the monolith's {@code FlowerBlock.field}. */
    private final String field;

    private final FieldPosition position;

    private final PollenColor color;

    private final Map<FlowerStateKey, FlowerStateData> states = new EnumMap<>(FlowerStateKey.class);

    @Setter
    private double value;

    private long lastIncrease;

    public FlowerBlock(String field, FieldPosition position, PollenColor color, double value) {
        this.field = field;
        this.position = position;
        this.color = color;
        this.value = value;
    }

    /**
     * The world-less constructor, for {@link #forTesting} only. It exists so the value arithmetic
     * can be tested without a server; a block built this way belongs to no field and to no world.
     */
    FlowerBlock(V3 position) {
        this("", FieldPosition.detached(position), PollenColor.WHITE, 0.0);
    }

    /**
     * A flower at these block coordinates holding this much pollen, for a test.
     *
     * <p>Package-private on purpose: the constructor it uses leaves the field name and the world
     * empty, so a test block is not a valid member of a field. Production code goes through
     * {@link FieldService}, which supplies both.
     */
    static FlowerBlock forTesting(int x, int y, int z, double value) {
        FlowerBlock block = new FlowerBlock(new V3(x, y, z));
        block.setValue(value);
        return block;
    }

    /**
     * The starting value for a flower configured at monolith growth stage {@code stage}.
     *
     * <p>Stage 0 is a third full and stage {@code STAGES - 1} is completely full, which keeps the
     * ordering the monolith's block-data ids had. {@link FieldService} uses this to turn the
     * weighted stage pick out of {@code field.yml}'s {@code value} into a value.
     */
    public static double valueForStage(int stage) {
        return (stage + 1) / (double) STAGES * MAX_VALUE;
    }

    /** How much pollen one no-argument regrowth step adds: one of the {@link #STAGES} stages. */
    public static double increaseStep() {
        return MAX_VALUE / STAGES;
    }

    /**
     * Whether this flower currently holds any pollen.
     *
     * <p>Zero is the empty state, and the monolith expressed exactly that by setting the world
     * block to {@code AIR}. There is no separate "planted but barren" flag, so a block that regrows
     * to zero reads as absent until the next {@link #increase(double)}.
     */
    public boolean hasFlower() {
        return value > 0;
    }

    /**
     * Adds {@code amount} pollen, up to {@link #MAX_VALUE} and no further.
     *
     * <p>A non-positive {@code amount} is ignored rather than applied. The monolith's
     * {@code increase()} took no argument so it could not be wrong; this one can, and a caller that
     * passed a negative amount would otherwise <em>remove</em> pollen from the block it was
     * regrowing.
     */
    public void increase(double amount) {
        if (amount <= 0) {
            return;
        }
        this.value = Math.min(MAX_VALUE, this.value + amount);
    }

    /**
     * One regrowth step: {@link #increaseStep()} pollen, and the regrowth clock restarts.
     *
     * <p>This is the monolith's {@code increase()}, which advanced the block one data value every
     * {@link #INCREASE_PERIOD} milliseconds.
     */
    public void increase() {
        this.increase(increaseStep());
        this.lastIncrease = TimeUtil.millis();
    }

    /**
     * Takes {@code amount} pollen, down to zero and no further.
     *
     * <p>Floors at zero rather than going negative: a negative value satisfies no predicate in the
     * game and would be an amount a later {@link #increase(double)} would have to climb out of. A
     * non-positive {@code amount} is ignored, for the reason given on {@link #increase(double)}.
     */
    public void decrease(double amount) {
        if (amount <= 0) {
            return;
        }
        this.value = Math.max(0, this.value - amount);
    }

    /**
     * When this flower next regrows, as a {@link TimeUtil#millis()} stamp.
     *
     * <p>{@code lastIncrease} starts at 0, so a flower that has never regrown reports a time in the
     * past and grows on the first sweep. That is the monolith's behaviour unchanged — its
     * {@code lastIncrease} defaulted the same way and its scheduler grew every block once on its
     * first tick.
     */
    public long getNextIncrease() {
        return lastIncrease + INCREASE_PERIOD;
    }

    public boolean containsState(FlowerStateKey state) {
        return states.containsKey(state);
    }

    public void setState(FlowerStateData state) {
        states.put(state.getStateKey(), state);
    }

    @SuppressWarnings("unchecked")
    public <T extends FlowerStateData> T getState(FlowerStateKey stateKey) {
        FlowerStateData state = states.get(stateKey);
        return state == null ? null : (T) state;
    }

    /** The world name this flower is in, or the empty string for a {@link #forTesting} block. */
    public String getWorld() {
        return position.world();
    }

    /**
     * The Bukkit location of this flower's block.
     *
     * <p>The one method here that reaches into the server, and it does so through
     * {@link Bukkit#getWorld(String)}. It throws rather than returning {@code null} when the world
     * is not loaded, because every caller dereferences the result immediately and a null here
     * would surface as a {@code NullPointerException} several frames away.
     */
    public Location getLocation() {
        String world = position.world();
        if (world.isEmpty()) {
            throw new IllegalStateException(
                    "This flower block is not in a world (it came from forTesting): " + position);
        }
        World bukkitWorld = Bukkit.getWorld(world);
        if (bukkitWorld == null) {
            throw new IllegalStateException(
                    "World '" + world + "' is not loaded; cannot locate the flower at " + position);
        }
        return new Location(bukkitWorld, position.x(), position.y(), position.z());
    }

}
