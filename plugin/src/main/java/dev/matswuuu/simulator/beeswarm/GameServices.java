package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.item.BssEquipment;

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
 * <p>The bee controller is here because it is the one service whose lifetime is not the
 * initializer's: it owns a scheduled Bukkit task and is reachable from anything that needs to
 * move a bee. The {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} built
 * beside it is deliberately <em>not</em> a component — it is reachable through
 * {@code beeController.getHandler(BeeHiveHandler.class)}, and a field nothing reads is the same lie
 * in a smaller package.
 *
 * <h2>{@code equipment} breaks that last rule, on purpose and for one slice</h2>
 *
 * <p>{@link BssEquipment} is the <b>only</b> component here that nothing reads yet. Its one
 * production caller in the monolith was {@code ChangeEquipmentPayloadListener} on
 * {@code bss:change-equipment}, which is a client-payload slice this wave does not reach, and
 * inventing a second caller — a starter kit, a shop grant, a command — would be inventing
 * gameplay. It is on the record because a wave that adds a shop or a payload listener needs it
 * reachable from somewhere other than a payload listener, and the alternative is the
 * {@code alien-simulator} shape: eight services appended to a 27-argument call, with twelve call
 * sites re-casting {@code playerService} to reach them.
 *
 * <p><b>Delete this paragraph's exception when a caller appears</b>, and check
 * {@code GameServices}'s rule above still holds. A component that has been reachable for two waves
 * and still is not is a different failure from one that never was.
 */
public record GameServices(ServerBeeEntityController beeController, BssEquipment equipment) {
}
