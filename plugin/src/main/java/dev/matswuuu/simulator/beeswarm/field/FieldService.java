package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.config.FieldConfig;
import dev.matswuuu.simulator.beeswarm.field.config.FieldDefinition;
import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.beeswarm.flower.FlowerService;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import dev.matswuuu.simulator.world.SimulatorWorldService;
import dev.matswuuu.world.zone.WorldZone;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class FieldService {

    public static final long RESPAWN_TICKS_INTERVAL = 20;
    /**
     * How many blocks below a player's feet a field still counts as under them, so a player jumping
     * on a field stays on it.
     */
    private static final int STANDING_DEPTH = 2;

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
            if (block.getType() != Material.AIR) return;

            Flower flower = flowerService.createFlower(flowerPicker.pick(), fieldDefinition.getName(), block);
            fieldFlowers.put(block.getBlockKey(), flower);
        });
//        if (fieldFlowers.isEmpty()) {
//            throw new IllegalStateException("Field %s has no flowers. zone=%s"
//                    .formatted(fieldDefinition.getName(), zone));
//        }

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

    /**
     * @return the fields in the worlds the player has access to, i.e. whose requirements they
     * completed, see {@link SimulatorWorldService#isAvailable}. A field outside every simulator
     * world is never available.
     */
    public List<Field> getAvailableFields(SimulatorPlayer simulatorPlayer) {
        List<Field> available = new ArrayList<>();
        for (Field field : fields.values()) {
            boolean accessible = worldService.getWorld(field.getZone().getWorld())
                    .filter(world -> worldService.isAvailable(simulatorPlayer, world))
                    .isPresent();
            if (accessible) {
                available.add(field);
            }
        }
        return available;
    }

    public Optional<Flower> getFieldFlower(Block block) {
        return Optional.ofNullable(flowers.get(block.getBlockKey()));
    }

    /**
     * Runs the action for every field flower, alive or not, in the pattern's blocks around the
     * center on the center's level. The pattern is not rotated, i.e. it faces {@link BlockFace#NORTH}.
     */
    public void forEachPatternFlower(Block center, CollectPattern pattern, Consumer<Flower> action) {
        forEachPatternFlower(center, pattern, BlockFace.NORTH, action);
    }

    /**
     * Runs the action for every field flower, alive or not, in the pattern's blocks around the
     * center on the center's level, the pattern rotated to the facing. The unrotated pattern faces
     * north, i.e. its top row is in front.
     *
     * @param facing {@link BlockFace#NORTH}, {@link BlockFace#EAST}, {@link BlockFace#SOUTH} or
     *               {@link BlockFace#WEST}
     * @throws IllegalArgumentException if the facing is not a cardinal direction
     */
    public void forEachPatternFlower(Block center,
                                     CollectPattern pattern,
                                     BlockFace facing,
                                     Consumer<Flower> action) {
        int quarterTurns = getQuarterTurns(facing);
        for (double[] offset : pattern.getBlockOffsets()) {
            double[] rotated = rotate(offset, quarterTurns);
            Block relative = center.getRelative((int) rotated[0], 0, (int) rotated[1]);
            getFieldFlower(relative).ifPresent(action);
        }
    }

    /**
     * @return clockwise quarter turns from north
     */
    private static int getQuarterTurns(BlockFace facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> throw new IllegalArgumentException("Not a cardinal facing: %s".formatted(facing));
        };
    }

    private static double[] rotate(double[] offset, int quarterTurns) {
        double x = offset[0];
        double z = offset[1];
        return switch (quarterTurns) {
            case 1 -> new double[]{-z, x};
            case 2 -> new double[]{-x, -z};
            case 3 -> new double[]{z, -x};
            default -> new double[]{x, z};
        };
    }

    /**
     * @return the field whose flowers grow in the block at the location or in one of the
     * {@value #STANDING_DEPTH} blocks below it, which is the field a player there stands on
     */
    public Optional<Field> getFieldAt(Location location) {
        Block block = location.getBlock();
        for (int depth = 0; depth <= STANDING_DEPTH; depth++) {
            Block below = block.getRelative(BlockFace.DOWN, depth);
            for (Field field : fields.values()) {
                if (field.getZone().contains(below)) {
                    return Optional.of(field);
                }
            }
        }
        return Optional.empty();
    }

    public void respawnFlowers() {
        for (Flower flower : flowers.values()) {
            if (flower.isReadyToRespawn()) {
                flowerService.respawnFlower(flower);
            }
        }
    }

}
