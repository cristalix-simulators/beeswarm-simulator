package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarm;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.hud.HudService;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

/**
 * Has the bees of every player standing in a conversion zone convert that player's pollen, see
 * {@link HiveConversion}, and calls them back when the player leaves.
 */
@Slf4j
public class HivePollenConversionService {

    public static final long TICKS_INTERVAL = 1;

    private static final int HUD_INTERVAL_TICKS = 20;
    private static final String HUD_INFO_ID = "hive-conversion";
    /**
     * Outlives the one-second resend, so the info stays up while the player stands in the zone and
     * fades out on its own shortly after they leave it.
     */
    private static final Duration HUD_INFO_LIFETIME = Duration.ofSeconds(2);

    private final List<WorldZone> conversionZones;
    private final BeeSwarmService beeSwarmService;
    private final HiveSlotService hiveSlotService;
    private final PollenConversionService pollenConversionService;
    private final HudService hudService;
    /**
     * Used on the main thread only.
     */
    private final RandomGenerator random = new SplittableRandom();
    /**
     * key = player id
     */
    private final Map<UUID, HiveConversion> conversions = new HashMap<>();

    public HivePollenConversionService(SimulatorWorldService worldService,
                                       BeeSwarmService beeSwarmService,
                                       HiveSlotService hiveSlotService,
                                       PollenConversionService pollenConversionService,
                                       HudService hudService,
                                       ConfigSupplier<HiveSlotConfig> hiveSlotConfig) {
        this.beeSwarmService = beeSwarmService;
        this.hiveSlotService = hiveSlotService;
        this.pollenConversionService = pollenConversionService;
        this.hudService = hudService;
        this.conversionZones = hiveSlotConfig.get().getConversionZones().stream()
                .map(worldService::requireZone)
                .toList();
    }

    /**
     * Starts converting for every player who stepped into a conversion zone, moves every conversion
     * on by a tick, and stops the ones whose player has left. A player inside several overlapping
     * zones converts once.
     *
     * <p>A failure is contained to its player, so it does not stall everyone else's conversion.
     */
    public void tick() {
        int tick = MinecraftServer.currentTick;
        Set<UUID> inside = new HashSet<>();
        for (WorldZone zone : conversionZones) {
            for (Player player : zone.getPlayers()) {
                inside.add(player.getUniqueId());
            }
        }

        Set<UUID> started = new HashSet<>();
        for (UUID playerId : inside) {
            if (!conversions.containsKey(playerId) && start(playerId)) {
                started.add(playerId);
            }
        }

        Iterator<HiveConversion> iterator = conversions.values().iterator();
        while (iterator.hasNext()) {
            HiveConversion conversion = iterator.next();
            BeeSwarm swarm = conversion.getSwarm();
            BeeSwarmPlayer simulatorPlayer = swarm.getOwner();
            Player player = simulatorPlayer.getPlayer();
            boolean stays = player != null && inside.contains(simulatorPlayer.getId());
            try {
                if (stays) {
                    beeSwarmService.fly(swarm, tick, conversion.tick(tick, player.getLocation()));
                    if (started.contains(simulatorPlayer.getId()) || tick % HUD_INTERVAL_TICKS == 0) {
                        updateHud(simulatorPlayer, conversion);
                    }
                } else if (player != null) {
                    beeSwarmService.fly(swarm, tick, conversion.stop(tick, player.getLocation()));
                }
            } catch (Exception exception) {
                log.error("Failed to convert hive pollen. playerId={}", simulatorPlayer.getId(), exception);
            }

            if (!stays) {
                iterator.remove();
            }
        }
    }

    /**
     * Ends the player's conversion at once, putting the pollen their bees carry back into the bag.
     * For a player leaving the server, so it has to run before their data is saved.
     */
    public void stop(BeeSwarmPlayer simulatorPlayer) {
        HiveConversion conversion = conversions.remove(simulatorPlayer.getId());
        Player player = simulatorPlayer.getPlayer();
        if (conversion == null || player == null) return;

        try {
            conversion.stop(MinecraftServer.currentTick, player.getLocation());
        } catch (Exception exception) {
            log.error("Failed to stop hive conversion. playerId={}", simulatorPlayer.getId(), exception);
        }
    }

    /**
     * @return whether the player has a swarm to convert with, which needs their mods loaded
     */
    private boolean start(UUID playerId) {
        BeeSwarmPlayer simulatorPlayer = SimulatorPlayer.get(playerId);
        if (simulatorPlayer == null) return false;

        return beeSwarmService.getSwarm(simulatorPlayer)
                .map(swarm -> {
                    conversions.put(playerId, new HiveConversion(swarm, hiveSlotService, pollenConversionService, random));
                    return true;
                })
                .orElse(false);
    }

    private void updateHud(BeeSwarmPlayer simulatorPlayer, HiveConversion conversion) {
        boolean hasPollen = pollenConversionService.getPollen(simulatorPlayer).greaterThan(BigNumber.ZERO);
        String text = hasPollen || conversion.isConverting()
                ? "§eПчёлы перерабатывают пыльцу в мёд..."
                : "§cНет пыльцы для переработки";
        hudService.setHudInfo(simulatorPlayer, HUD_INFO_ID, null, text, HUD_INFO_LIFETIME);
    }

}
