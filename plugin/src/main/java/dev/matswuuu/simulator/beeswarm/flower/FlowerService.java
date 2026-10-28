package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerConfig;
import dev.matswuuu.simulator.beeswarm.flower.config.FlowerDefinition;

public class FlowerService {

    private final ConfigSupplier<FlowerConfig> flowerConfig;

    public FlowerService(ConfigSupplier<FlowerConfig> flowerConfig) {
        this.flowerConfig = flowerConfig;
    }

    public Flower createFlower(String flowerName) {
        FlowerDefinition flowerDefinition = flowerConfig.get().getFlowers().stream()
                .filter(definition -> definition.getName().equals(flowerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown flower: " + flowerName));
        return Flower.builder()
                .name(flowerDefinition.getName())
                .harvestValue(flowerDefinition.getHarvestValue())
                .blockMaterial(flowerDefinition.getBlockMaterial())
                .blockData(flowerDefinition.getBlockData())
                .respawnTime(flowerDefinition.getRespawnTime())
                .build();
    }

}
