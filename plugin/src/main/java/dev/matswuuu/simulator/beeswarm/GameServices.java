package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;

/**
 * Carries the game's services to the player initializer and to services that need them. Exists
 * to avoid the 27-positional-argument constructor that {@code alien-simulator} uses.
 *
 * <p>Each wave adds the components it actually builds — one component at a time, each a one-line
 * change here plus one at the construction site. A field for a service that does not exist yet
 * would be a lie the compiler could not catch.
 *
 * <p><b>It is built in {@code registerBeans()}, not in the constructor.</b>
 * {@code SimulatorModule} assigns its own service fields in {@code preInit()}, and
 * {@code AbstractModule.init()} runs {@code preInit()} → {@code registerBeans()} → {@code postInit()},
 * so anything the game builds for itself belongs in the middle. A component needing
 * {@code worldService} or {@code statService} could not be built any earlier, and
 * {@link BeeSwarmSimulatorModule} documents why in detail.
 *
 * <p>The one component here is the bee controller, because it is the one service whose lifetime is
 * not the initializer's: it owns a scheduled Bukkit task and is reachable from anything that needs
 * to move a bee. The {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} built
 * beside it is deliberately <em>not</em> a component — it is reachable through
 * {@code beeController.getHandler(BeeHiveHandler.class)}, and a field nothing reads is the same lie
 * in a smaller package.
 */
public record GameServices(ServerBeeEntityController beeController) {
}
