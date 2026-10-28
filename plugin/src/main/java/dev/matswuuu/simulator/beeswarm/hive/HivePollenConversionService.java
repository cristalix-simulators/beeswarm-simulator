package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotConfig;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

@Slf4j
public class HivePollenConversionService {

    public static final long TICKS_INTERVAL = 20;

    private final List<WorldZone> conversionZones;
    private final PollenConversionService pollenConversionService;

    public HivePollenConversionService(SimulatorWorldService worldService,
                                       PollenConversionService pollenConversionService,
                                       ConfigSupplier<HiveSlotConfig> hiveSlotConfig) {
        this.pollenConversionService = pollenConversionService;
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
                .forEach(this::convertPollen);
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

}
