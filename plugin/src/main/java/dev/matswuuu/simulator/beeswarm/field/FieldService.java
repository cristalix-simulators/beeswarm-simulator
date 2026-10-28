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

public class FieldService {

    private final Map<String, Field> fields = new HashMap<>();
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

        Long2ObjectMap<Flower> flowers = new Long2ObjectOpenHashMap<>();
        for (Block block : zone.getBlocks()) {
            flowers.put(block.getBlockKey(), flowerService.createFlower(flowerPicker.pick()));
        }

        Field field = Field.builder()
                .name(fieldDefinition.getName())
                .displayName(fieldDefinition.getDisplayName())
                .zone(zone)
                .flowers(flowers)
                .build();
        fields.put(field.getName(), field);
    }

}
