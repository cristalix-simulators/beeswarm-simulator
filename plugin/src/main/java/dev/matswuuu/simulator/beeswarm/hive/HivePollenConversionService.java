package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.hud.HudService;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

@Slf4j
public class HivePollenConversionService {

    public static final long TICKS_INTERVAL = 20;

    private static final String HUD_INFO_ID = "hive-conversion";
    /**
     * Outlives the one-second resend, so the info stays up while the player stands in the zone and
     * fades out on its own shortly after they leave it.
     */
    private static final Duration HUD_INFO_LIFETIME = Duration.ofSeconds(2);

    private final List<WorldZone> conversionZones;
    private final PollenConversionService pollenConversionService;
    private final HudService hudService;

    public HivePollenConversionService(SimulatorWorldService worldService,
                                       PollenConversionService pollenConversionService,
                                       HudService hudService,
                                       ConfigSupplier<HiveSlotConfig> hiveSlotConfig) {
        this.pollenConversionService = pollenConversionService;
        this.hudService = hudService;
        this.conversionZones = hiveSlotConfig.get().getConversionZones().stream()
                .map(worldService::requireZone)
                .toList();
    }

    /**
     * Every bee in the hive of each player standing in a conversion zone converts that player's
     * pollen. A player inside several overlapping zones is processed once per tick.
     */
    public void tick() {
        conversionZones.stream()
                .flatMap(zone -> zone.getPlayers().stream())
                .distinct()
                .map(player -> SimulatorPlayer.<BeeSwarmPlayer>get(player.getUniqueId()))
                .filter(Objects::nonNull)
                .forEach(simulatorPlayer -> {
                    convertPollen(simulatorPlayer);
                    updateHud(simulatorPlayer);
                });
    }

    private void convertPollen(BeeSwarmPlayer simulatorPlayer) {
        try {
            simulatorPlayer.getHiveSlots().values().stream()
                    .map(HiveSlot::getBee)
                    .filter(Objects::nonNull)
                    .forEach(bee -> pollenConversionService.convertPollen(simulatorPlayer, bee));
        } catch (Exception exception) {
            log.error("Failed to convert hive pollen. playerId={}", simulatorPlayer.getId(), exception);
        }
    }

    private void updateHud(BeeSwarmPlayer simulatorPlayer) {
        BigNumber pollen = simulatorPlayer.getResource("pollen")
                .map(GameResource::getValue)
                .orElse(BigNumber.ZERO);
        String text = pollen.lessThanOrEqual(BigNumber.ZERO)
                ? "§cНет пыльцы для переработки"
                : "§eПчёлы перерабатывают пыльцу в мёд...";
        hudService.setHudInfo(simulatorPlayer, HUD_INFO_ID, null, text, HUD_INFO_LIFETIME);
    }

}
