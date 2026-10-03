package dev.matswuuu.simulator.beeswarm.field;

import org.bukkit.World;

/**
 * The one translation from a Bukkit {@link World} to the identity this project names a world by:
 * {@link dev.matswuuu.simulator.world.SimulatorWorld#getId}.
 *
 * <h2>Why this exists, and what it replaced</h2>
 *
 * <p>There used to be no translation, because there was no decision: a Bukkit location became a
 * {@link FieldPosition} by asking the location's world for its
 * {@link World#getName() name}, and a configured field declared the world the same way — so both
 * sides were <em>Bukkit world names</em> and the code read consistently.
 *
 * <p>That stopped being true the moment {@code configs/field.yml} was written. Every field there
 * declares {@code world: 'apiary'}, which is the <b>platform's</b> world id — the value
 * {@code SimulatorWorldService} keys its own {@code Map<String, SimulatorWorld>} by, read from the
 * world config rather than from a Bukkit world folder name. So the two conventions were already
 * unequal in production: flowers were registered under {@code apiary} and looked up under whatever
 * Bukkit called the loaded world. {@link FieldService#getFlowerBlock(org.bukkit.Location)} answered
 * {@code null} for every block of every field. The two {@code String}s are the same type, so nothing
 * threw.
 *
 * <p><b>The convention is now one convention.</b> A {@link FieldPosition}'s world is a
 * {@code SimulatorWorld} id everywhere, which is the same identity {@code BssToken.worldId},
 * {@code HiveZone.worldId()} and {@code EnemyMobService}'s spawn points already used. This interface
 * is the only remaining crossing from the other side, and it is named rather than inlined so that
 * "which Bukkit world is this id" has exactly one answer in the repository.
 *
 * <h2>Why a seam and not the service</h2>
 *
 * <p>{@link dev.matswuuu.simulator.world.SimulatorWorldService} exposes exactly the two calls this
 * needs — {@code getWorld(org.bukkit.World)} and {@code getWorld(String)} — but it cannot be built
 * off a server: its constructor wants a {@code org.bukkit.plugin.Plugin}, an
 * {@code IMapService} and a config supplier. The platform's own {@code getWorld(org.bukkit.World)}
 * already compares through {@code SimulatorWorld.getMap().getWorld()}, which is Bukkit identity
 * rather than a name, so the resolution it performs is the correct one and there is nothing to
 * reimplement here.
 *
 * <p>So this is the seventh seam of this shape in this repository — after {@code WorldFlowers},
 * {@code WorldWeather}, {@code PlayerPositions}, {@code StructureNpcPlacer}'s world lookup,
 * {@code WorldHiveSlots}, {@code HiveZone} and {@code EnemyMobService} — and it exists for the same
 * reason every one of them does: <b>the composition root is the only place that knows how platform
 * state becomes a Bukkit object, or the other way round.</b> {@code FieldService} is constructed
 * 54 times across this module's tests and none of them has a server, so the translation arrives as a
 * value and a test supplies a table.
 *
 * <p><b>Main thread only</b> in production, because the platform's {@code getWorld(org.bukkit.World)}
 * reads loaded world state. Every caller is an event handler or a Bukkit repeating task.
 */
@FunctionalInterface
public interface WorldIds {

    /**
     * The {@link dev.matswuuu.simulator.world.SimulatorWorld} id of {@code world}.
     *
     * @param world a Bukkit {@link World} — usually {@code location.getWorld()}. A null world is
     *              the {@code "no world, no position"} case {@link FieldPosition#detached} and the
     *              {@code Location} overloads already answer, and is {@code null} rather than a
     *              throw.
     * @return the id, or {@code null} when {@code world} is null or is <b>not a world this
     *         platform manages</b>. The second case is a real answer and not a failure: a Bukkit
     *         world the world config does not declare cannot name a field, so a lookup in it finds
     *         nothing — which is what {@link FieldService#getFlowerBlock(org.bukkit.Location)}
     *         reports for a block that is not in a field anyway.
     */
    String idOf(World world);
}