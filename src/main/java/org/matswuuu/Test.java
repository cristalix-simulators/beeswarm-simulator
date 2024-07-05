package org.matswuuu;

import com.mongodb.MongoClientSettings;
import com.mongodb.connection.TransportSettings;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class Test {

    BeeSwarmWorldService beeSwarmWorldService;

    @PostConstruct
    public void init() {
//        Pair<WorldData, Cylinder> pair = worldService.getZoneAndWorld("test1");
//        var world = pair.getFirst().getWorld();
//        var cyl = pair.getSecond();
//        var mid = cyl.getCentre();
//        var center = new Location(world, mid.getX(), mid.getY(), mid.getZ()).getBlock();
//        var radius = (int) cyl.getRadius();
//
//        for (int x = -radius; x <= radius; x++) {
//            for (int y = -radius; y <= radius; y++) {
//                for (int z = -radius; z <= radius; z++) {
//                    var b = center.getRelative(x, y, z);
//                    if (center.getLocation().distanceSquared(b.getLocation()) <= radius * radius) {
//                        b.setType(Material.SPONGE);
//                    }
//                }
//            }
//        }
    }

}
