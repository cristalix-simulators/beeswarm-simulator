package org.matswuuu.field;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.matswuuu.utils.*;
import org.matswuuu.world.WorldData;
import org.matswuuu.world.WorldService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.build.models.Box;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public final class FieldService implements Listener {

    WorldService worldService;
    Map<String, Field> fields;

    @PostConstruct
    public void init() {
//        for (var field : fields.values()) {
//            Pair<WorldData, Box> pair = worldService.getZoneAndWorld(field.getName());
//            var worldData = pair.getFirst();
//            var world = worldData.getWorld();
//            var box = pair.getSecond();
//
//            var value = field.getValue();
//            ProbabilityMap<Integer> colorMap;
//            if (value == 0)
//                colorMap = new ProbabilityMap.Builder<Integer>()
//                        .put(1, 1)
//                        .put(99, 0)
//                        .build();
//            else if (value == 1)
//                colorMap = new ProbabilityMap.Builder<Integer>()
//                        .put(75, 1)
//                        .put(25, 0)
//                        .build();
//            else
//                colorMap = new ProbabilityMap.Builder<Integer>()
//                        .put(60, value)
//                        .put(25, value - 1)
//                        .put(15, value - 2)
//                        .build();
//
//            var aabb = new AxisAlignedBB(world, box).addMaxY(5);
//            var area = worldService.getVolume(world, box).stream()
//                    .map(l -> new FlowerBlock(l, field.getColors().get(),
//                            colorMap.get(), field.getFieldColor()))
//                    .toList();
//
//            field.setWorld(worldData.getWorldName());
//            field.setAabb(aabb);
//            field.setArea(area);
//        }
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

    public Field getField(Block block) {
        for (var f : fields.values())
            if (f.getAabb().contains(block)) return f;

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
        var aabb = field.getAabb();
        var pos1 = aabb.getMin();
        var pos2 = aabb.getMax();
        var x = (pos1.getX() + pos2.getX()) / 2;
        var z = (pos1.getZ() + pos2.getZ()) / 2;

        var world = worldService.getWorldData(field.getWorld()).getWorld();
        return new Location(world, x, pos1.getY() , z);
    }

    public Field getRandomField(long beesRequired, Field... except) {
        var exceptList = List.of(except);
        var fieldList = fields.values().stream()
                .filter(f -> (f.getBeesRequired() <= beesRequired) &&
                        (f.getFieldColor() != Field.FieldColor.INFINITY) &&
                        !exceptList.contains(f))
                .toList();
        var random = new Random();

        return fieldList.get(random.nextInt(fieldList.size()));
    }

    public boolean isOnField(User user) {
        var field = getField(user);
        if (field == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            return true;
        }

        return false;
    }

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent event) {
        event.setCancelled(event.getBlock().getType() == Material.RED_ROSE);
    }

}
