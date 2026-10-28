package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.config.FieldConfig;
import dev.matswuuu.simulator.beeswarm.field.config.FieldDefinition;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FieldService {

    private final Map<String, Field> fields = new HashMap<>();
    /**
     * key = bukkit block key
     */
    private final Long2ObjectMap<Flower> flowers = new Long2ObjectOpenHashMap<>();
    private final SimulatorWorldService worldService;
    private final FlowerService flowerService;
    private final ConfigSupplier<FieldConfig> fieldConfig;

    public FieldService(SimulatorWorldService worldService,
                        FlowerService flowerService,
                        ConfigSupplier<FieldConfig> fieldConfig) {
        this.worldService = worldService;
        this.flowerService = flowerService;
        this.fieldConfig = fieldConfig;
        fieldConfig.get().getFields().forEach(this::initField);
    }

    private void initField(FieldDefinition fieldDefinition) {
        WorldZone zone = worldService.requireZone(fieldDefinition.getZone());
        WeightedRandomPicker<String> flowerPicker = new WeightedRandomPicker<>(fieldDefinition.getFlowers());

        Long2ObjectMap<Flower> fieldFlowers = new Long2ObjectOpenHashMap<>();
        for (Block block : zone.getBlocks()) {
            Flower flower = flowerService.createFlower(flowerPicker.pick());
            fieldFlowers.put(block.getBlockKey(), flower);
        }

        Field field = Field.builder()
                .name(fieldDefinition.getName())
                .displayName(fieldDefinition.getDisplayName())
                .zone(zone)
                .flowers(fieldFlowers)
                .build();
        fields.put(field.getName(), field);
        flowers.putAll(fieldFlowers);
    }

    public Optional<Flower> getFlower(Block block) {
        return Optional.ofNullable(flowers.get(block.getBlockKey()));
    }

}
