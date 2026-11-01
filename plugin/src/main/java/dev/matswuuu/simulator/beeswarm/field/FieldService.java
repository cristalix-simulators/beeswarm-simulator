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

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FieldService {

    public static final long RESPAWN_TICKS_INTERVAL = 20;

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
        zone.forEachBlock(block -> {
            Flower flower = flowerService.createFlower(flowerPicker.pick(), block);
            fieldFlowers.put(block.getBlockKey(), flower);
        });
        if (fieldFlowers.isEmpty()) {
            throw new IllegalStateException("Field %s has no flowers".formatted(fieldDefinition.getName()));
        }

        Field field = Field.builder()
                .name(fieldDefinition.getName())
                .displayName(fieldDefinition.getDisplayName())
                .textureDisplay(fieldDefinition.getTextureDisplay())
                .zone(zone)
                .flowers(fieldFlowers)
                .build();
        fields.put(field.getName(), field);
        flowers.putAll(fieldFlowers);
    }

    public Optional<Field> getField(String name) {
        return Optional.ofNullable(fields.get(name));
    }

    public Collection<Field> getFields() {
        return Collections.unmodifiableCollection(fields.values());
    }

    public Optional<Flower> getFieldFlower(Block block) {
        return Optional.ofNullable(flowers.get(block.getBlockKey()));
    }

    public void respawnFlowers() {
        for (Flower flower : flowers.values()) {
            if (flower.isReadyToRespawn()) {
                flowerService.respawnFlower(flower);
            }
        }
    }

}
