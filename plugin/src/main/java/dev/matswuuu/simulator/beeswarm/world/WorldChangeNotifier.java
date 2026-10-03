package dev.matswuuu.simulator.beeswarm.world;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import gg.cristalix.wada.transfer.ModTransfer;
import lombok.RequiredArgsConstructor;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Tells a client which simulator world its player is standing in, on {@link BssChannel#CHANGE_WORLD}.
 * The monolith's two world listeners — {@code PlayerChangedWorldEventListener} and
 * {@code GamePlayerInitializeWorldEventListener} — collapsed into the two handlers below, because on
 * this platform they differ only in where the id comes from and in nothing else.
 *
 * <h2>This is the one part of the world family the platform did not take</h2>
 *
 * <p>Everything else in the monolith's world service is superseded by
 * {@code SimulatorWorldService}: the world catalogue, the lookup by name and by Bukkit world, the
 * teleport, the accessible-world filter, the menu and both commands. Verified against the resolved
 * {@code dev.matswuuu.simulator:plugin} jar, whose {@code WorldListener.onPlayerChangedWorld} does
 * the {@code setCurrentWorld} half of the monolith's change listener, and whose
 * {@code TeleportWorldMenu} sends the monolith's menu payload on {@code sim:world-open-menu} rather
 * than on {@link BssChannel#WORLD_MENU_OPEN}.
 *
 * <p><b>The packet is the exception, and it had no producer anywhere.</b> A search of every class in
 * the resolved jar finds the string {@code change_world} nowhere in it, and this repository's only
 * reference was the frozen constant in {@code BssChannel}. So the client half — the monolith's
 * {@code mod-common} {@code WorldService}, which keeps a {@code worldName} field and fires an element
 * event and a world event on receipt — was listening to a channel nobody wrote to. This class is the
 * writer.
 *
 * <h2>Two id seams, and that is the module's shape rather than a test convenience</h2>
 *
 * <p>This class takes {@link #startingWorldId} and {@link #worldIdOf} instead of a
 * {@code SimulatorWorldService}, because that service cannot be mocked on this module's test
 * classpath — verified, not assumed: a Mockito mock of it fails with
 * {@code NoClassDefFoundError: ru/cristalix.core.map.IMapService}, which its constructor signature
 * names and which {@code ru.cristalix.core:bukkit-api} alone supplies. {@code HiveZone} and
 * {@code WorldHiveSlots} record the same wall for {@code BaseWorld}.
 *
 * <p>It is also the <b>right</b> shape, and the reason is the world-identity ruling: a
 * {@code SimulatorWorld} is the only thing that can name a world here, so translating Bukkit to that
 * id belongs where the service is reachable — the composition root — and a class that cannot name a
 * {@code World} cannot reintroduce a {@code World.getName()} comparison. This is
 * {@code StructureNpcPlacer}'s {@code Function<String, World>} and the module's
 * {@code findWorld}/{@code findPosition} seams, and it is why neither this class nor its tests can
 * drift back onto a Bukkit world name.
 *
 * <h2>Nothing listens to it yet, and that is the mod module's shape rather than a gap here</h2>
 *
 * <p>The {@code mod} module is a twelve-line entrypoint and sends nothing either way, so this packet
 * currently reaches nobody. It is kept for the same reason
 * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler#notifyClient}
 * keeps sending {@link BssChannel#HIVE_CONVERT} with no reader: the channel is frozen, the monolith
 * sent exactly this, and a client that arrives later should not also have to re-derive that the
 * server pushes the current world unprompted on every change. A client arriving to no producer would
 * have to invent that rule, which is the kind of thing each person invents differently.
 *
 * <h2>Two sends, and neither is redundant with the other</h2>
 *
 * <p>The join send is a <b>seed</b>: the client starts with an empty {@code worldName}, and a login
 * that changes no world would leave it there forever. The change send is the update. The monolith had
 * the same pair, in the same two listeners, and both are preserved — including the monolith's habit of
 * naming the <em>starting</em> world on login, because the login teleport went there.
 *
 * <p><b>{@link EventPriority#MONITOR} on join and {@link EventPriority#LOWEST} on the change</b> are
 * the monolith's own priorities, the second read straight off its {@code getPriority()} override.
 * They are also right here for a reason that is not politeness: on join, MONITOR runs after the
 * platform's own {@code PlayerJoinEventListener} has run the initializer and teleported, so the id
 * named is where the player actually is; on a change, LOWEST runs before anything else reacts to the
 * move.
 *
 * <h2>A world the platform does not manage is skipped, and the monolith threw</h2>
 *
 * <p>The monolith wrote {@code beeSwarmWorld.getMapName()} with no null check, so a player who
 * changed world into anything the game did not own raised an NPE inside a LOWEST Bukkit listener.
 * Bukkit catches and logs a listener exception and carries on, so the observable outcome of the
 * monolith's crash and of this skip are the same: <b>the client is not told</b>. Only the stack trace
 * is gone. That is worth the divergence because the platform itself treats an unmanaged world as a
 * real state rather than an error — its own {@code WorldListener} writes {@code setCurrentWorld(null)}
 * for exactly this case instead of throwing.
 */
@RequiredArgsConstructor
public class WorldChangeNotifier implements Listener {

    /**
     * The starting world's {@code SimulatorWorld} id, i.e. the composition root's
     * {@code worldService.getStartingWorld().getId()}.
     *
     * <p>A {@link Supplier}, not a {@code Supplier<SimulatorWorld>}: this class has no business
     * holding a world object, and an id is the only thing a client is ever sent.
     */
    private final Supplier<String> startingWorldId;

    /**
     * A Bukkit world's {@code SimulatorWorld} id, or {@code null} for a world the platform does not
     * manage — i.e. the composition root's
     * {@code worldService.getWorld(world).map(SimulatorWorld::getId).orElse(null)}.
     */
    private final Function<World, String> worldIdOf;

    /**
     * Both handlers, in the order a join runs them: the seed, then the change.
     *
     * <p>Split out from the event methods so a test can drive the whole class without a Bukkit
     * server — the same reason {@code BeeHiveHandler.now()} and
     * {@code ServerBeeHiveHandler.notifyClient} are overridable. The two seam calls are the only
     * reads either handler needs, and neither needs the event itself.
     */
    void report(Player player) {
        onJoin(player);
        onChange(player);
    }

    /**
     * The login seed: the starting world, because that is where the platform's initializer puts a
     * joining player.
     *
     * <p>Names the starting world rather than wherever the player is standing. At MONITOR the
     * initializer has already teleported, so the two usually agree — and where they do not, the
     * starting world is what the monolith named, because its login handler both told the client
     * {@code START} and teleported there in the same tick.
     *
     * <p>A {@code null} id here is fatal to the handler rather than sent. {@code getStartingWorld()}
     * is {@code getWorld(startingWorldId).orElseThrow(...)} — verified in the resolved jar, where the
     * supplier news {@code IllegalStateException("Starting world is missing")} — so the only way to
     * reach a null is a seam wired to something else, and a client told "no world" would be worse
     * than a loud failure here.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        onJoin(event.getPlayer());
    }

    /**
     * Every world change, reporting the world the player arrived in.
     *
     * <p>A world the platform does not manage is skipped rather than reported as {@code null}: see
     * the class comment. There is no third answer — a client cannot be told "no world", and the
     * monolith's missing null check would have sent nothing either.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        onChange(event.getPlayer());
    }

    private void onJoin(Player player) {
        send(player, Objects.requireNonNull(this.startingWorldId.get(),
                "the starting world's id resolved to null, which the platform's getStartingWorld() "
                        + "cannot produce"));
    }

    private void onChange(Player player) {
        String worldId = this.worldIdOf.apply(player.getWorld());
        if (worldId != null) {
            send(player, worldId);
        }
    }

    /**
     * The one packet, and the only method that needs a live server.
     *
     * <p>Protected for {@code BeeHiveHandler.now()}'s reason: a test exercises both resolutions and
     * the skip without standing one up. The payload is a bare {@link String}, so the buffer is
     * {@code writeString} and nothing else — the monolith's {@code ModTransferManager.send} wrote the
     * same lone argument.
     */
    protected void send(Player player, String worldId) {
        new ModTransfer().writeString(worldId).send(BssChannel.CHANGE_WORLD, player);
    }

}