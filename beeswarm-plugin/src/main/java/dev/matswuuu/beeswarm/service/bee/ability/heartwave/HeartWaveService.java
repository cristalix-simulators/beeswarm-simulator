package dev.matswuuu.beeswarm.service.bee.ability.heartwave;

import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HeartWaveService {

    private static final Material TYPE = Material.CONCRETE;
    private static final byte MID = 4;

    Map<Integer, List<Vector>> hearts = new HashMap<>();
    Map<String, BoundingBox> uniqueBoundingBoxes;

    @SuppressWarnings("deprecation")
    @PostConstruct
    public void init() {
        var entries = uniqueBoundingBoxes.entrySet().stream()
                .filter(e -> e.getKey().startsWith("heart"))
                .toList();
        for (var e : entries) {
            var blocks = e.getValue().getBlocks();
            var vectors = new ArrayList<Vector>();

            var mid = blocks.stream()
                    .filter(v -> v.getState().getRawData() == MID)
                    .findFirst()
                    .orElseThrow();
            var x = mid.getX();
            var y = mid.getY();
            var z = mid.getZ();

            for (var block : blocks) {
                if (block.getType() != TYPE) continue;
                var vector = new Vector(x - block.getX(), y - block.getY(), z - block.getZ());
                vectors.add(vector);
            }

            var size = Integer.parseInt(e.getKey().replace("heart-", ""));
            hearts.put(size, vectors);
        }
    }

    public Collection<Location> getLocations(Location mid, int size) {
        size = Math.min(hearts.size(), size);

        var world = mid.getWorld();
        var x = mid.getX();
        var y = mid.getY();
        var z = mid.getZ();

        var locations = new ArrayList<Location>();
        for (var vector : hearts.get(size)) {
            var location = new Location(world, vector.getX() + x, vector.getY() + y, vector.getZ() + z);
            locations.add(location);
        }

        return locations;
    }

}
