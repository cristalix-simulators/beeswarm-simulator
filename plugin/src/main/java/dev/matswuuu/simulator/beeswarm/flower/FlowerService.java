package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerConfig;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerDefinition;
import dev.matswuuu.simulator.beeswarm.flower.state.FlowerState;
import dev.matswuuu.simulator.beeswarm.flower.state.FlowerStateHandler;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
public class FlowerService {

    public static final long STATE_TICKS_INTERVAL = 20;

    private final Map<Class<? extends FlowerState>, FlowerStateHandler<?>> stateHandlers = new HashMap<>();
    /**
     * The states applied to any flower and not removed yet. States compare by identity.
     */
    private final Set<FlowerState> activeStates = new HashSet<>();
    private final ConfigSupplier<FlowerConfig> flowerConfig;
    private final PollenService pollenService;

    public FlowerService(ConfigSupplier<FlowerConfig> flowerConfig, PollenService pollenService) {
        this.flowerConfig = flowerConfig;
        this.pollenService = pollenService;
    }

    @SuppressWarnings("deprecation")
    public Flower createFlower(String flowerName, String fieldName, Block block) {
        FlowerDefinition flowerDefinition = flowerConfig.get().getFlowers().stream()
                .filter(definition -> definition.getName().equals(flowerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown flower: %s".formatted(flowerName)));
        Block underBlock = block.getRelative(BlockFace.DOWN);
        Flower flower = Flower.builder()
                .name(flowerDefinition.getName())
                .fieldName(fieldName)
                .color(flowerDefinition.getColor())
                .harvestValue(flowerDefinition.getHarvestValue())
                .blockMaterial(flowerDefinition.getBlockMaterial())
                .blockData(flowerDefinition.getBlockData())
                .respawnTimeMillis(flowerDefinition.getRespawnTime().toMillis())
                .block(block)
                .underBlockMaterial(underBlock.getType())
                .underBlockData(underBlock.getData())
                .build();

        respawnFlower(flower);
        return flower;
    }

    public void collectFlower(BeeSwarmPlayer simulatorPlayer, Flower flower) {
        collectFlower(simulatorPlayer, flower, null);
    }

    /**
     * @param gatherAmount the most pollen to take from the flower, {@code null} for no cap, as the
     *                     player's tool harvests
     */
    public void collectFlower(BeeSwarmPlayer simulatorPlayer,
                              Flower flower,
                              BigNumber gatherAmount) {
        collectFlower(simulatorPlayer, flower, gatherAmount, 1);
    }

    /**
     * @param gatherAmount the most pollen to take from the flower, {@code null} for no cap
     * @param multiplier   the share of the taken pollen the player gets, as a bomb ability collects
     *                     part of it per flower color
     */
    public void collectFlower(BeeSwarmPlayer simulatorPlayer,
                              Flower flower,
                              BigNumber gatherAmount,
                              double multiplier) {
        if (!flower.isAlive()) return;

        pollenService.addPollen(simulatorPlayer, flower, gatherAmount, multiplier);
        flower.setNextRespawnTime(System.currentTimeMillis() + flower.getRespawnTimeMillis());

        Block block = flower.getBlock();
        if (block.getType() == flower.getBlockMaterial()) {
            block.setTypeAndDataFast(Material.AIR.getId(), (byte) 0);
        }
    }

    public void respawnFlower(Flower flower) {
        flower.setNextRespawnTime(0);
        Block block = flower.getBlock();
        if (block.getType() == Material.AIR) {
            block.setTypeAndDataFast(flower.getBlockMaterial().getId(), flower.getBlockData());
        }
    }

    public <T extends FlowerState> void registerStateHandler(Class<T> type, FlowerStateHandler<T> handler) {
        stateHandlers.put(type, handler);
    }

    @SuppressWarnings("unchecked")
    private Optional<FlowerStateHandler<FlowerState>> getStateHandler(FlowerState state) {
        return Optional.ofNullable((FlowerStateHandler<FlowerState>) stateHandlers.get(state.getClass()));
    }

    /**
     * @throws IllegalArgumentException if no handler is registered for the state's type
     */
    private FlowerStateHandler<FlowerState> requireStateHandler(FlowerState state) {
        return getStateHandler(state).orElseThrow(() -> new IllegalArgumentException(
                "No flower state handler. type=%s".formatted(state.getClass().getSimpleName())));
    }

    /**
     * Removes the states whose remove time passed. A failing handler does not stop the others.
     */
    public void tickStates() {
        long now = System.currentTimeMillis();
        List<FlowerState> expiredStates = activeStates.stream()
                .filter(state -> state.getRemoveTime() <= now)
                .toList();
        for (FlowerState state : expiredStates) {
            try {
                removeState(state);
            } catch (RuntimeException e) {
                log.warn("Failed to remove flower state. type={}", state.getClass().getSimpleName(), e);
            }
        }
    }

    /**
     * Applies the state to the flower until its remove time. A state of the same type the flower
     * already has is removed first.
     *
     * @throws IllegalArgumentException if no handler is registered for the state's type
     * @throws IllegalStateException    if the state is already applied to a flower
     */
    public void applyState(Flower flower, FlowerState state) {
        FlowerStateHandler<FlowerState> handler = requireStateHandler(state);
        state.bind(flower);

        FlowerState previous = flower.getStates().get(state.getClass());
        if (previous != null) {
            removeState(previous);
        }

        flower.getStates().put(state.getClass(), state);
        activeStates.add(state);
        handler.onStart(state);
    }

    private void removeState(FlowerState state) {
        if (!activeStates.remove(state)) return;
        state.getFlower().getStates().remove(state.getClass(), state);
        requireStateHandler(state).onRemove(state);
    }

}
