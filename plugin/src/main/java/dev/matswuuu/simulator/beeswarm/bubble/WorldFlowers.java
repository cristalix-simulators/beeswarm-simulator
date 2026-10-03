package dev.matswuuu.simulator.beeswarm.bubble;

/**
 * Whether a block is a flower <em>in the world</em>, as opposed to inside a configured field.
 *
 * <p>The monolith's bubble pop asked two questions of every block in its disc and required both to
 * be yes:
 *
 * <pre>{@code
 *   var flowerBlock = fieldService.getFlowerBlock(block);
 *   if (flowerBlock == null || !fieldService.isFlower(block)) continue;
 * }</pre>
 *
 * <p>The first is a lookup in {@code FieldService}'s own map. The second is
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldService#isFlower(org.bukkit.block.Block)}, which
 * goes the other way — {@code PollenBlocks.isPollen(block)}, a real {@code Block#getTypeId()} read
 * on a real {@code World}. The two disagree when the world has been edited underneath the map: a
 * flower whose block was replaced still has a {@code FlowerBlock} and would be collected from
 * without this check.
 *
 * <h2>Why it is a seam and not a direct call</h2>
 *
 * <p>{@link #isFlower(String, int, int, int)} takes a <b>{@link
 * dev.matswuuu.simulator.world.SimulatorWorld} id</b> and three block coordinates, because
 * {@link Bubble} holds a {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} — which
 * carries that id — and converting that back into a Bukkit {@code Location} needs a resolved world.
 * Turning an id into a Bukkit {@code World} is the composition root's job, and a unit test cannot do
 * it: {@code Bukkit.getWorld} has no answer off a server, and it would be the wrong call anyway,
 * since it looks a Bukkit world <em>name</em> up rather than a platform id.
 *
 * <p>So the composition root supplies the resolution and the test supplies a table. This is the
 * fourth seam of this shape in this repository, after {@code ServerBeeGatherHandler.player(UUID)},
 * {@link dev.matswuuu.simulator.beeswarm.util.PlayerPositions} and
 * {@code BeeSwarmPlayerService}'s player lookup, and it exists for the same reason: the composition
 * root is the only place that knows how platform state becomes a Bukkit object.
 *
 * <p><b>Main thread only.</b> It reads a block, so it must run where chunks are loaded — which for
 * its one production caller, {@link BubbleService#tick()}, is a Bukkit repeating task.
 */
@FunctionalInterface
public interface WorldFlowers {

    /**
     * @param world a {@link dev.matswuuu.simulator.world.SimulatorWorld} id — the same convention
     *              {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition#world()} carries
     * @return whether the block at those coordinates is a pollen block in that world.
     *         {@code false} for a world that is not loaded and for an unloaded chunk, which is
     *         {@link dev.matswuuu.simulator.beeswarm.field.PollenBlocks#isPollen}'s own answer and
     *         not an error: a bubble whose world unloaded pays nothing and stays until it expires,
     *         which is strictly better than throwing out of the sweep.
     */
    boolean isFlower(String world, int x, int y, int z);
}
