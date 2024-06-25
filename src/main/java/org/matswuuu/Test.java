package org.matswuuu;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.matswuuu.utils.Pair;
import org.matswuuu.world.WorldData;
import org.matswuuu.world.WorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.build.models.Cylinder;
import ru.cristalix.core.build.models.Point;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class Test {

    WorldService worldService;

    @PostConstruct
    public void init() {
        Pair<WorldData, Cylinder> pair = worldService.getZoneAndWorld("test1");
        var world = pair.getFirst().getWorld();
        var cyl = pair.getSecond();
        var mid = cyl.getCentre();
        var center = new Location(world, mid.getX(), mid.getY(), mid.getZ()).getBlock();
        var radius = (int) cyl.getRadius();

        for(int x = -radius; x <= radius; x++) {
            for(int y = -radius; y <= radius; y++) {
                for(int z = -radius; z <= radius; z++) {
                    var b = center.getRelative(x, y, z);
                    if(center.getLocation().distance(b.getLocation()) <= radius) {
                        b.setType(Material.SPONGE);
                    }
                }

            }
        }

    }

}
