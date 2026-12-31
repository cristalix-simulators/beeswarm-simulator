package dev.matswuuu.simulator.beeswarm.hive;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotConfig;
import dev.matswuuu.simulator.beeswarm.hive.config.HiveSlotDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.util.TableUtils;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.world.SimulatorWorld;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.WorldPoint;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Location;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class HiveSlotService {

    private final Table<String, String, List<HiveSlotModel>> slots = HashBasedTable.create();
    /**
     * key = slot id
     */
    private final Map<Integer, HiveSlotModel> models = new HashMap<>();
    /**
     * key = slot id
     */
    private final Map<Integer, Location> conversionPoints = new HashMap<>();
    private final VisualObjectService visualObjectService;
    private final SimulatorWorldService worldService;
    private final GameObjectService gameObjectService;
    private final ConfigSupplier<HiveSlotConfig> hiveSlotConfig;

    public HiveSlotService(VisualObjectService visualObjectService,
                           SimulatorWorldService worldService,
                           GameObjectService gameObjectService,
                           ConfigSupplier<HiveSlotConfig> hiveSlotConfig) {
        this.visualObjectService = visualObjectService;
        this.worldService = worldService;
        this.gameObjectService = gameObjectService;
        this.hiveSlotConfig = hiveSlotConfig;
        init(hiveSlotConfig.get());
    }

    public static int getSlotId(String worldId, String id, int index) {
        return Objects.hash(worldId, id, index);
    }

    private void init(HiveSlotConfig config) {
        requireBeeDefinition(config.getInitBeeName());

        for (SimulatorWorld simulatorWorld : worldService.getWorlds()) {
            simulatorWorld.getMap().getPoints(HiveSlotDefinition.SPAWN_POINT).stream()
                    .sorted(
                            Comparator.<WorldPoint>comparingDouble(point -> point.getLocation().getY())
                                    .thenComparingDouble(point -> point.getLocation().getX())
                                    .thenComparingDouble(point -> point.getLocation().getZ())
                    )
                    .forEach(this::addSlot);
        }

        int count = config.getInitialSlotsCount();
        slots.cellSet().forEach(cell -> {
            int available = cell.getValue().size();
            if (count > available) {
                throw new IllegalStateException(
                        "Invalid hive slot count for %s:%s: %s, available: %s"
                                .formatted(cell.getRowKey(), cell.getColumnKey(), count, available)
                );
            }
        });
    }

    private void addSlot(WorldPoint point) {
        SimulatorWorld simulatorWorld = worldService.requireWorld(point.getWorld());
        String worldId = simulatorWorld.getId();
        String[] tag = point.getTag().split(" ");

        String id = tag[0];
        HiveSlotDefinition slotDefinition = getSlotDefinition(id)
                .orElseThrow(() -> new IllegalStateException("Unknown hive slot id on %s:%s"
                        .formatted(worldId, point.getLocation().toVector())));

        String[] coordinates = Arrays.copyOfRange(tag, 1, tag.length);
        Location location = point.getAdjustedLocation(coordinates);
        int index = Objects.requireNonNullElse(slots.get(worldId, id), List.of()).size();
        int slotId = getSlotId(worldId, id, index);

        HiveSlotModel model = new HiveSlotModel(location);
        model.setModelDisplay(slotDefinition.getModelDisplay());
        model.setBeeTextures(slotDefinition.getBeeTextures());
        model.setEmptyTexture(slotDefinition.getEmptyTexture());
        model.setSlotId(slotId);
        model.setDisplayName(getDisplayName(slotDefinition, index));
        model.setOccupantProvider(viewer -> viewer.getHiveSlot(slotId)
                .map(HiveSlot::getBee)
                .orElse(null));
        model.setAvailableProvider(viewer -> viewer.getHiveSlot(slotId).isPresent());
        visualObjectService.addVisualObjects(model);
        TableUtils.listAdd(slots, worldId, id, model);
        models.put(slotId, model);
        double[] beeOffset = slotDefinition.getBeeOffset();
        conversionPoints.put(slotId, location.clone().add(beeOffset[0], beeOffset[1], beeOffset[2]));

        log.info("Added hive slot. worldId={}, id={}, index={}, slotId={}, location={}",
                worldId, id, index, slotId, location.toVector());
    }

    private static String getDisplayName(HiveSlotDefinition slotDefinition, int index) {
        return slotDefinition.getDisplayName()
                .replace("%index%", String.valueOf(index + 1));
    }

    /**
     * @return where a bee converting pollen stays in the slot, or empty if no slot on the map has
     * that id
     */
    public Optional<Location> getConversionPoint(int slotId) {
        return Optional.ofNullable(conversionPoints.get(slotId)).map(Location::clone);
    }

    /**
     * Re-sends the slot's visual to the player, e.g. after its bee's level changed.
     */
    public void updateSlotVisual(BeeSwarmPlayer simulatorPlayer, int slotId) {
        HiveSlotModel model = models.get(slotId);
        if (model == null) return;

        visualObjectService.updateViewers(simulatorPlayer, model);
    }

    public Optional<HiveSlotDefinition> getSlotDefinition(String id) {
        return hiveSlotConfig.get().getSlots().stream()
                .filter(slotDefinition -> slotDefinition.getId().equals(id))
                .findFirst();
    }

    private BeeDefinition requireBeeDefinition(String beeName) {
        GameObjectDefinition<?> definition = gameObjectService.requireDefinition(beeName);
        if (!(definition instanceof BeeDefinition beeDefinition)) {
            throw new IllegalStateException("Definition is not a bee: %s".formatted(beeName));
        }
        return beeDefinition;
    }

    public void initializeSlots(BeeSwarmPlayer simulatorPlayer) {
        removeStaleSlots(simulatorPlayer);

        HiveSlotConfig config = hiveSlotConfig.get();
        int count = config.getInitialSlotsCount();
        BeeDefinition initBeeDefinition = requireBeeDefinition(config.getInitBeeName());
        slots.cellSet().forEach(cell -> {
            String worldId = cell.getRowKey();
            String id = cell.getColumnKey();
            for (int index = 0; index < count; index++) {
                int slotId = getSlotId(worldId, id, index);
                if (simulatorPlayer.getHiveSlots().containsKey(slotId)) continue;

                HiveSlot slot = new HiveSlot();
                Bee bee = gameObjectService.create(initBeeDefinition, simulatorPlayer);
                slot.setBee(bee);
                simulatorPlayer.getHiveSlots().put(slotId, slot);
                log.info("Initialized hive slot. playerId={}, worldId={}, id={}, index={}, slotId={}, bee={}",
                        simulatorPlayer.getId(), worldId, id, index, slotId, bee.getName());
            }
        });

        log.info("Initialized hive slots. playerId={}, initialCount={}, totalSlots={}",
                simulatorPlayer.getId(), count, simulatorPlayer.getHiveSlots().size());

        for (HiveSlot slot : simulatorPlayer.getHiveSlots().values()) {
            if (slot.getBee() != null) {
                gameObjectService.normalize(slot.getBee());
            }
        }
    }

    /**
     * Drops saved slots that no longer match a slot placed on the map, together with their bees.
     */
    private void removeStaleSlots(BeeSwarmPlayer simulatorPlayer) {
        simulatorPlayer.getHiveSlots().entrySet().removeIf(entry -> {
            int slotId = entry.getKey();
            if (models.containsKey(slotId)) return false;

            log.info("Removed stale hive slot. playerId={}, slotId={}, bee={}",
                    simulatorPlayer.getId(), slotId, entry.getValue().getBee());
            return true;
        });
    }

}
