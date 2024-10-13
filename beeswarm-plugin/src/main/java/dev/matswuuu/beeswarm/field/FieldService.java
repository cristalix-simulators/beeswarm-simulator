package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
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
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldService {

    GameWorldService gameWorldService;
    GamePlayerService gamePlayerService;
    Map<String, Field> fields;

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
            var area = bb.getLocations().stream()
                    .map(l -> new FlowerBlock(l, field.getColors().get(),
                            colorMap.get(), field.getFieldColor()))
                    .toList();

            bb.addHeight(5);
            field.setWorld(gameWorldService.getGameWorld(bb.getWorld()).getName());
            field.setBoundingBox(bb);
            field.setArea(area);
        }
    }

    public Field getField(String fieldName) {
        return fields.get(fieldName);
    }

    public FlowerBlock getFlowerBlock(Block block) {
        for (var f : fields.values())
            for (var fb : f.getArea())
                if (fb.getBlock().equals(block)) return fb;

        return null;
    }

    public FlowerBlock getFlowerBlock(Location location) {
        return getFlowerBlock(location.getBlock());
    }

    public Field getField(Block block) {
        for (var f : fields.values())
            if (f.getBoundingBox().contains(block)) return f;

        return null;
    }

    public Field getField(Location location) {
        return getField(location.getBlock());
    }

    public Field getField(FlowerBlock fb) {
        for (var f : fields.values())
            if (f.getArea().contains(fb)) return f;

        return null;
    }

    public Field getField(Player player) {
        return getField(player.getLocation().getBlock());
    }

    public Field getField(User user) {
        return getField(user.getPlayer());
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

    public List<User> getUsersOnField(Field field) {
        return gamePlayerService.getOnlineGamePlayers(User.class).stream()
                .filter(user -> field.equals(getField(user)))
                .toList();
    }

}
