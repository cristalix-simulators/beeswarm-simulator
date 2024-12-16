package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import it.unimi.dsi.fastutil.longs.LongSet;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.logging.log4j.core.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldService {

    private static final String KEY = "%s-%s";

    Map<String, FlowerBlock> flowerBlockMap = new HashMap<>();
    GameWorldService gameWorldService;
    Map<String, Field> fields;

    private String getKey(Location location) {
        return KEY.formatted(location.getWorld().getUID(), location.toBlockKey());
    }

    @PostConstruct
    public void init() {
        for (var field : Set.copyOf(fields.values())) {
            var value = field.getValue();
            ProbabilityMap<Integer> colorMap;
            if (value == 0)
                colorMap = new ProbabilityMap.Builder<Integer>()
                        .put(1, 1)
                        .put(99, 0)
                        .build();
            else if (value == 1)
                colorMap = new ProbabilityMap.Builder<Integer>()
                        .put(75, 1)
                        .put(25, 0)
                        .build();
            else
                colorMap = new ProbabilityMap.Builder<Integer>()
                        .put(60, value)
                        .put(25, value - 1)
                        .put(15, value - 2)
                        .build();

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

    public Field getField(FlowerBlock flowerBlock) {
        if (flowerBlock == null) return null;
        return fields.values().stream()
                .filter(field -> field.getArea().contains(flowerBlock))
                .findFirst()
                .orElse(null);
    }

    public Field getField(Location location) {
        return getField(location.getBlock());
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
        var fieldList = fields.values().stream()
                .filter(f -> (fieldColor == Field.FieldColor.ANY || f.getFieldColor() == fieldColor) &&
                                f.getFieldColor() != Field.FieldColor.INFINITIVE &&
                                f.getBeesRequired() <= beesRequired &&
                        !exceptList.contains(f))
                .toList();

        return RandomUtil.getRandomElement(fieldList);
    }

    public Field verifyOnField(User user) {
        var field = getField(user);
        if (field == null)
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
        return field;
    }

}
