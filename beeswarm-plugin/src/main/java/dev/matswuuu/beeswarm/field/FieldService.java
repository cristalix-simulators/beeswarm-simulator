package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.field.configuration.FieldProperties;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.LocationKey;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.util.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.BlockUtils;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@EnableConfigurationProperties(FieldProperties.class)
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldService {

    Map<LocationKey, FlowerBlock> flowerBlockMap = new HashMap<>();
    GameWorldService gameWorldService;
    Map<String, Field> fields;

    private LocationKey getKey(Location location) {
        var worldHash = location.getWorld().hashCode();
        return new LocationKey(worldHash, location.toBlockKey());
    }

    private LocationKey getKey(FlowerBlock flowerBlock) {
        return getKey(flowerBlock.getLocation());
    }

    @PostConstruct
    public void init() {
        for (var field : Set.copyOf(fields.values())) {
            var map = new HashMap<Integer, Double>();
            for (int i = 0; i <= field.getValue(); i++) {
                map.put(i, i + 1.45);
            }
            var colorMap = new ProbabilityMap<>(map);
            var possibleColors = new ProbabilityMap<>(field.getColors());

            var bb = gameWorldService.<CylinderBB>getUniqueBoundingBox(field.getName());

            for (var location : bb.getLocations()) {
                var builder = field.getFieldColor() == Field.FieldColor.INFINITIVE ?
                        InfinitiveFlowerBlock.builder() :
                        FlowerBlock.builder();

                var flowerBlock = builder.field(field.getName())
                        .location(location)
                        .color(possibleColors.get())
                        .value(colorMap.get())
                        .build();

                addFlowerBlock(flowerBlock);
            }

            bb.addHeight(5);
            field.setWorld(gameWorldService.getGameWorld(bb.getWorld()).getName());
            field.setBoundingBox(bb);
        }
    }

    public void addFlowerBlock(FlowerBlock flowerBlock) {
        flowerBlockMap.put(getKey(flowerBlock), flowerBlock);

        var fieldArea = getField(flowerBlock).getArea();
        fieldArea.add(flowerBlock);
    }

    public void removeFlowerBlock(FlowerBlock flowerBlock) {
        flowerBlockMap.remove(getKey(flowerBlock), flowerBlock);

        var fieldArea = getField(flowerBlock).getArea();
        fieldArea.remove(flowerBlock);
    }

    public Field getField(String fieldName) {
        return fields.get(fieldName);
    }

    public FlowerBlock getFlowerBlock(Location location) {
        return flowerBlockMap.get(getKey(location));
    }

    public FlowerBlock getFlowerBlock(Block block) {
        return getFlowerBlock(block.getLocation());
    }

    public Set<FlowerBlock> getFlowerBlocks(Collection<Block> blocks) {
        return blocks.stream()
                .map(this::getFlowerBlock)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public Set<FlowerBlock> getFlowerBlocks0(Collection<Location> locations) {
        return locations.stream()
                .map(this::getFlowerBlock)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public Collection<Field> getFields() {
        return fields.values();
    }

    public Collection<FlowerBlock> getFlowerBlocks() {
        return flowerBlockMap.values();
    }

    public Field getField(FlowerBlock flowerBlock) {
        return flowerBlock == null ? null : getField(flowerBlock.getField());
    }

    public Field getField(Location location) {
        return getField(getFlowerBlock(location));
    }

    public Field getField(Block block) {
        return getField(block.getLocation());
    }

    public Field getField(Player player) {
        return getField(player.getLocation());
    }

    public Field getField(GamePlayer gamePlayer) {
        return getField(gamePlayer.getPlayer());
    }

    public boolean isFlower(Block block) {
        return block != null && FlowerBlock.FLOWERS.contains(block.getType());
    }

    public boolean isFlower(Location location) {
        var block = BlockUtils.getBlock(location);
        return isFlower(block);
    }

    public Set<Field> getOpenFields(User gamePlayer) {
        var beesAmount = gamePlayer.getBees().getAmount();
        return fields.values().stream()
                .filter(field -> field.getBeesRequired() <= beesAmount)
                .collect(Collectors.toSet());
    }

    public Field getRandomField(Field.FieldColor fieldColor, long beesRequired, Field... except) {
        var exceptList = List.of(except);

        var list = new ArrayList<Field>();
        for (var field : fields.values()) {
            if (exceptList.contains(field)) continue;
            if (field.getFieldColor() == Field.FieldColor.INFINITIVE) continue;
            if (field.getBeesRequired() > beesRequired) continue;
            if ((fieldColor != Field.FieldColor.ANY && field.getFieldColor() != fieldColor)) continue;

            list.add(field);
        }

        return RandomUtil.getRandomElement(list);
    }

    public Field verifyOnField(User user) {
        var field = getField(user);
        if (field == null)
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
        return field;
    }

    public Collection<FlowerBlock> getArea(Location mid, int radius) {
        return BlockUtils.getVolume(mid, radius).stream()
                .map(this::getFlowerBlock)
                .filter(Objects::nonNull)
                .toList();
    }

}
