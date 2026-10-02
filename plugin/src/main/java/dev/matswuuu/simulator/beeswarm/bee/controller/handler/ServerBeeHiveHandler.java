package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.BssChannel;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.util.V3;
import gg.cristalix.wada.transfer.ModTransfer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

/**
 * The server half of the hive: the one that pays out honey and the one that knows where the hive
 * slots are. Ported from the monolith's
 * {@code dev.matswuuu.beeswarm.bee.handler.ServerBeeHiveHandler}, which exists only because the
 * monolith also ran this chain on the client to draw cosmetic bees — the client's subclass left
 * {@code makeHoney} empty so the re-simulation would not pay twice. The {@code mod} module has no
 * bee code in this port, so only the server subclass exists and the two are not mirrored.
 *
 * <h2>Self-registering, and registration order is load-bearing</h2>
 *
 * <p>{@link BeeHiveHandler}'s constructor calls {@code registerHandler(this)}, so this handler is in
 * the chain as a side effect of constructing it. Anything that later calls
 * {@code beeEntityController.getHandler(BeeHiveHandler.class)} — {@link PollenConversionService}
 * when a hive runs dry, and {@link dev.matswuuu.simulator.beeswarm.hive.HiveManager} when a player
 * enters the {@code hiveconvert} zone — reads that registry and gets {@code null} if this was never
 * built.
 * The conversion service therefore has to be constructed <em>before</em> this one, and whatever
 * registers the zone has to be constructed after it.
 *
 * <h2>DOC DRIFT, corrected</h2>
 *
 * <p>This paragraph used to sit here marked {@code DOC DRIFT (this file is frozen; fix when the
 * freeze lifts)}, because two claims in this class comment had gone stale. Both are corrected now:
 *
 * <ul>
 *   <li><b>"nothing constructs it"</b> stopped being true at Task 12. It was true of the shape as
 *       first written and is now simply false: {@code BeeSwarmSimulatorModule.registerBeans()}
 *       constructs this with real seams, {@code WorldHiveSlots} for {@link HiveSlotSource} and
 *       {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts} for
 *       {@link BeeProductionSource}. The seam that used to throw rather than pay a placeholder —
 *       {@code UnportedBeeProduction}, before {@code configs/bee.yml} carried all thirty-seven of
 *       the monolith's bee types — was itself replaced by the bee-type slice, so the "harder to
 *       notice and easier to ship wrong" risk this section warned about is now covered by real
 *       amounts rather than by a refusal.</li>
 *   <li><b>{@code HiveManager}</b> was described here as "the not-yet-ported {@code HiveManager}".
 *       The hive slice ported it, and it is built by the statement immediately after this one in the
 *       same {@code registerBeans()} — handed to the platform's {@code ZoneIntersectionService},
 *       which is the second half of the order this section is about.</li>
 * </ul>
 */
public class ServerBeeHiveHandler extends BeeHiveHandler {

    private final HiveSlotSource hiveSlots;
    private final PollenConversionService conversionService;
    private final BeeProductionSource beeProduction;

    /**
     * How a player id becomes the player. The monolith's {@code GamePlayerUtil.getGamePlayer} has no
     * platform equivalent — {@code SimulatorPlayerService} does not expose a lookup, and
     * {@code SimulatorPlayer.get(UUID)} is a static that goes through {@code Bukkit}, which a unit
     * test cannot call. A function keeps the lookup out of this class and lets the composition root
     * choose, which is the only place that knows how a player is resolved.
     */
    private final Function<UUID, BeeSwarmPlayer> playerLookup;

    public ServerBeeHiveHandler(BeeEntityController beeEntityController,
                                HiveSlotSource hiveSlots,
                                PollenConversionService conversionService,
                                BeeProductionSource beeProduction,
                                Function<UUID, BeeSwarmPlayer> playerLookup) {
        super(beeEntityController);
        this.hiveSlots = Objects.requireNonNull(hiveSlots, "hiveSlots");
        this.conversionService = Objects.requireNonNull(conversionService, "conversionService");
        this.beeProduction = Objects.requireNonNull(beeProduction, "beeProduction");
        this.playerLookup = Objects.requireNonNull(playerLookup, "playerLookup");
    }

    @Override
    public V3 getHiveSlotPosition(int beeIndex) {
        return hiveSlots.position(beeIndex);
    }

    /**
     * One completed spin. The monolith resolved the bee by index out of the player's bee list and
     * handed it to the conversion service, which read {@code getProductionAmount()} off it; here the
     * service asks {@link BeeProductionSource} for the same number, because {@code BeeEntry} has no
     * such field.
     *
     * <p>A player who logged out mid-spin resolves to {@code null}. That is a normal race — the zone
     * exit is a quit event — so it is dropped rather than thrown, the same way the monolith's
     * {@code GamePlayerUtil.getGamePlayer} returning nothing would have been.
     */
    @Override
    public void makeHoney(UUID playerId, int beeIndex) {
        BeeSwarmPlayer player = playerLookup.apply(playerId);
        if (player == null) {
            return;
        }
        conversionService.convert(player, beeProduction.productionAmount(player, beeIndex));
    }

    @Override
    public void setConverting(UUID playerId, boolean converting) {
        super.setConverting(playerId, converting);
        notifyClient(playerId, converting);
    }

    /**
     * Pushes the flag to the client on {@link BssChannel#HIVE_CONVERT}, the channel the monolith's
     * {@code ServerBeeHiveHandler} used for exactly this.
     *
     * <p>Nothing listens yet: the {@code mod} module has no hive code, so this packet is currently
     * received by nobody. It is kept because the channel is frozen and the client half is a recorded
     * later wave, and because sending it is what the monolith did — a client that arrives later
     * should not also have to re-derive that the server pushes this and not the other way round.
     *
     * <p>Two guards, both needed. {@code Bukkit.getPlayer} answers {@code null} for a player who has
     * left, and the chain may run one more time before the quit is processed. And this is Bukkit API,
     * so it is main-thread only, which it is: the chain runs from the tick loop.
     *
     * <p>Overridable for the same reason {@link BeeGatherHandler#now()} is: this is the only method
     * on the class that needs a live server, and a test that exercises the rest must not be forced
     * to stand one up.
     */
    protected void notifyClient(UUID playerId, boolean converting) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            return;
        }
        new ModTransfer().writeBoolean(converting).send(BssChannel.HIVE_CONVERT, player);
    }

}
