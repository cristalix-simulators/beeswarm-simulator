package dev.matswuuu.simulator.beeswarm.phenomenon;

/**
 * Turns a phenomenon's storm on across every game world at once, and off again.
 *
 * <p>The monolith's three handlers all iterated the same thing:
 *
 * <pre>{@code
 *   for (var gameWorld : gameWorldService.getGameWorlds().values()) {
 *       world.setStorm(true);          // RainPhenomenonHandler
 *       BiomeUtil.changeBiome(world, Biome.TAIGA_COLD, -X, X, -Z, Z);   // SnowPhenomenonHandler
 *   }
 * }</pre>
 *
 * <p>and only the {@code setStorm} half survives this port — see {@link PhenomenonService} for why
 * the biome half does not, and why carrying it "for fidelity" would have been a map-destroying
 * change nobody had reviewed.
 *
 * <h2>Why a seam and not a direct call</h2>
 *
 * <p>{@code World#setStorm} is Bukkit, and a unit test cannot call it. The obstacle is not the
 * setter — it is getting from a platform world to a Bukkit one at all:
 * {@code SimulatorWorldService.getWorlds()} answers {@code Collection<SimulatorWorld>}, a
 * {@code SimulatorWorld} names its id, and turning that into the Bukkit {@code World} the setter
 * lives on means {@code SimulatorWorld.getMap().getWorld()}, whose return type is
 * {@code dev.matswuuu.world.BaseWorld}. That class cannot be mocked on this module's test classpath:
 * its signature needs {@code ru.cristalix.core:bukkit-api}, and a Mockito mock of it fails with
 * {@code NoClassDefFoundError}. So the loop over worlds and the map lookup both belong in the
 * composition root, which is the only place that knows how platform state becomes a Bukkit object.
 *
 * <p>This is the fifth seam of that shape in this repository, after {@code WorldFlowers},
 * {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService}'s two seams,
 * {@code StructureNpcPlacer}'s {@code findWorld} and {@code HiveZone}'s point lookup, and each exists
 * for the same reason.
 *
 * <p><b>Why the seam takes no world argument.</b> Every one of the monolith's three call sites was a
 * loop over <em>all</em> game worlds, so the loop is not a decision a phenomenon makes — it is the
 * shape of the operation. Putting the ids in the signature would have moved an unconditional "every
 * world" into three call sites that could disagree with each other, which is the {@code GameServices}
 * lie in a smaller shape.
 *
 * <p><b>Main thread only.</b> It writes world state. Its only production caller is
 * {@link PhenomenonService#update()}, which is a Bukkit repeating task.
 */
@FunctionalInterface
public interface WorldWeather {

    /**
     * Sets the storm flag on every game world.
     *
     * @param storm {@code true} when a phenomenon begins, {@code false} when it ends
     */
    void setStorm(boolean storm);
}