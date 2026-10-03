package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

/**
 * One flame, and everything the sweep needs to service it. The monolith's
 * {@code dev.matswuuu.beeswarm.flame.Flame}.
 *
 * <h2>Two fields differ from the monolith, and both are forced</h2>
 *
 * <ul>
 *   <li><b>{@link FieldPosition} instead of {@code org.bukkit.Location}.</b> The monolith's flame
 *       held a live Bukkit {@code Location}, which carries a reference to a {@code World} and can
 *       be mutated by whoever holds it while a sweep is walking the registry. It is also the type
 *       that made the monolith's own {@code FieldService.getFlowerBlocks0} the only route to the
 *       surrounding flowers. {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} is the
 *       repo's block position — world <em>id</em> plus integer coordinates — and
 *       {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getFlowerBlock(FieldPosition)}
 *       takes it directly, so nothing here needs a Bukkit type at all. That id is the same
 *       {@link dev.matswuuu.simulator.world.SimulatorWorld} id the flame's own world guard
 *       compares against; see {@link FieldPosition} for the one convention.</li>
 *   <li><b>{@link Collection} rather than a bare {@code Set}.</b> {@code FlowerBlock} is a Lombok
 *       {@code @Getter} class with no {@code equals}, so a {@code Set} of them is an
 *       <em>identity</em> set: the monolith's {@code Collectors.toSet()} was collecting distinct
 *       objects, which is what it wanted, but the declared type implied deduplication that never
 *       happened. <code>FlameService</code> builds the collection and {@link #flowerBlocks()} is the only
 *       reader, so the honest type is "whatever the service built".</li>
 * </ul>
 *
 * <h2>{@code removeTime} is absolute, and one pass collects past it</h2>
 *
 * <p>The sweep removes a flame when {@code now > removeTime}, and it collects <em>before</em> that
 * comparison — so a flame pays for one last collection on the pass it dies. That is the monolith's
 * order and it is preserved; see {@link FlameService#tick()}.
 *
 * <h2>What the payload carried and this does not</h2>
 *
 * <p>{@code SpawnFlamesPayload.FlameData} held exactly {@code (x, y, z, removeTime)} — the
 * {@link #position()} and the {@link #removeTime()} — and its only reader is a client listener on
 * {@code bss:flame-spawn}. Everything a client would draw from is here; nothing else was ever on
 * the wire. See <code>FlameService</code> for why no payload is sent.
 */
public record Flame(UUID playerId,
                    FieldPosition position,
                    double multiplier,
                    Collection<FlowerBlock> flowerBlocks,
                    long removeTime) {

    /**
     * Copy the block set, so a caller cannot mutate a live flame's state after the registry has
     * taken it.
     *
     * <p>The monolith passed its {@code Set} by reference into a Guava {@code Cache}, so anything
     * holding the set it built could add flowers to a running flame. Copying costs one allocation
     * per spawn and makes the record's claim to be a value true.
     */
    public Flame {
        flowerBlocks = Set.copyOf(flowerBlocks);
    }
}
