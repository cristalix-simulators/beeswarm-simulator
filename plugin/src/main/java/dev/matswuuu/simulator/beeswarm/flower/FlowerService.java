package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerConfig;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.pollen.PollenService;
import dev.matswuuu.simulator.number.BigNumber;
import org.bukkit.Material;
import org.bukkit.block.Block;

public class FlowerService {

    private final ConfigSupplier<FlowerConfig> flowerConfig;
    private final PollenService pollenService;

    public FlowerService(ConfigSupplier<FlowerConfig> flowerConfig, PollenService pollenService) {
        this.flowerConfig = flowerConfig;
        this.pollenService = pollenService;
    }

    public Flower createFlower(String flowerName, Block block) {
        FlowerDefinition flowerDefinition = flowerConfig.get().getFlowers().stream()
                .filter(definition -> definition.getName().equals(flowerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown flower: %s".formatted(flowerName)));
        Flower flower = Flower.builder()
                .name(flowerDefinition.getName())
                .color(flowerDefinition.getColor())
                .harvestValue(flowerDefinition.getHarvestValue())
                .blockMaterial(flowerDefinition.getBlockMaterial())
                .blockData(flowerDefinition.getBlockData())
                .respawnTimeMillis(flowerDefinition.getRespawnTime().toMillis())
                .block(block)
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

}
