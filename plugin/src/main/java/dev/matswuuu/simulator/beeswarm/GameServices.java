package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.badge.BssBadgeService;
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
 *
 * <h2>{@code badges} is a component with a caller, and the caller is the reason it is a component</h2>
 *
 * <p>{@link BssBadgeService} could have been built in the composition root and left there, the way
 * {@code AbilityService} is — a statement with no assignment. It could not: the badge <em>bonuses</em>
 * reach {@code getStatValue} through a per-player {@code StatProvider}, and the platform's only
 * per-player hook is {@code SimulatorPlayerInitializer.initializeData}, which is constructed with
 * this record. So the service is reachable from exactly one place, exactly once, and the record is
 * how.
 *
 * <p>Unlike {@link BssEquipment}, though, it <b>is</b> read: {@code BssBadgeService.register} is
 * called on every login, so a promotion on a player's second session reaches their stat value. The
 * two components that do <em>not</em> pay out today are the two that cannot — the equipment's
 * callers were client payloads, and a badge's producers are the collection funnel and the mob and
 * ability systems, all later waves. {@code BssBadgeService}'s class comment names the two lines
 * that would wire the first of them, in a frozen package.
 */
public record GameServices(ServerBeeEntityController beeController,
                           BssEquipment equipment,
                           BssBadgeService badges) {
}
