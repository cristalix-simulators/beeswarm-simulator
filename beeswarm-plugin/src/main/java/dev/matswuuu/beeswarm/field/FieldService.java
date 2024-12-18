package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSets;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldService {

    Long2ObjectMap<FlowerBlock> flowerBlockMap = new Long2ObjectOpenHashMap<>();
    GameWorldService gameWorldService;
    Map<String, Field> fields;

    private long getKey(Location location) {
        var hash = location.getWorld().getUID().hashCode();
        return hash + location.toBlockKey();
    }

    @PostConstruct
    public void init() {
        for (var field : Set.copyOf(fields.values())) {
            var map = new HashMap<Integer, Double>();
            for (int i = 0; i < field.getValue() + 1; i++) {
                map.put(i, i + 1.45);
            }
            var colorMap = new ProbabilityMap<>(map);

            CylinderBB bb = gameWorldService.getUniqueBoundingBox(field.getName());
            var area = new ArrayList<FlowerBlock>();

            for (var location : bb.getLocations()) {
                var flowerBlock = new FlowerBlock(
                        location,
                        field.getColors().get(),
                        colorMap.get(),
                        field.getFieldColor()
                );

                flowerBlockMap.put(getKey(location), flowerBlock);
                area.add(flowerBlock);
            }

            bb.addHeight(5);
            field.setWorld(gameWorldService.getGameWorld(bb.getWorld()).getName());
            field.setBoundingBox(bb);
            field.setArea(area);
        }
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

    public Field getField(FlowerBlock flowerBlock) {
        if (flowerBlock == null) return null;
        return fields.values().stream()
                .filter(field -> field.getArea().contains(flowerBlock))
                .findFirst()
                .orElse(null);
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

}
