package dev.matswuuu.beeswarm.field;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesBean;
import org.springframework.boot.context.properties.ConfigurationPropertiesBinding;
import org.springframework.boot.context.properties.ConfigurationPropertiesBindingPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FieldService implements Listener {

    GameWorldService gameWorldService;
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

            var costyl = gameWorldService.getUniqueBoundingBox(field.getName());
            if (!(costyl instanceof CylinderBB aabb)) {
                fields.remove(field.getName());
                continue;
            }
            var area = aabb.getLocations().stream()
                    .map(l -> new FlowerBlock(l, field.getColors().get(),
                            colorMap.get(), field.getFieldColor()))
                    .toList();

            aabb.addHeight(5);
            field.setWorld(gameWorldService.getGameWorld(aabb.getWorld()).getName());
            field.setBoundingBox(aabb);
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

    public Field getField(FlowerBlock fb) {
        for (var f : fields.values())
            if (f.getArea().contains(fb)) return f;

        return null;
    }

    public Field getField(Player player) {
        var loc = player.getLocation();
        return getField(loc.getBlock());
    }

    public Field getField(User user) {
        return getField(user.getPlayer());
    }

    public Location getMid(Field field) {
        return field.getBoundingBox().getMid();
    }

    public Field getRandomField(Field.FieldColor fieldColor, long beesRequired, Field... except) {
        var exceptList = List.of(except);
        var fieldList = fields.values().stream()
                .filter(f -> (fieldColor == Field.FieldColor.ANY || f.getFieldColor() == fieldColor) &&
                                f.getFieldColor() != Field.FieldColor.INFINITY &&
                                f.getBeesRequired() <= beesRequired &&
                        !exceptList.contains(f))
                .toList();

        var random = new Random();
        return fieldList.get(random.nextInt(fieldList.size()));
    }

    public Field verifyOnField(User user) {
        var field = getField(user);
        if (field == null)
            MessageUtil.sendMessage(user, "beeswarm.field.notification");

        return field;
    }

}
