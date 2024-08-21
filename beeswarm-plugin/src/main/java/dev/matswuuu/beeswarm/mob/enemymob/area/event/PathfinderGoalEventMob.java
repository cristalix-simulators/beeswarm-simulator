package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.beeswarm.utils.RandomUtil;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PathfinderGoal;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathfinderGoalEventMob extends PathfinderGoal {

    EntityEventMob entity;
    BoundingBox area;
    World bukkitWorld;

    public PathfinderGoalEventMob(EntityEventMob entity) {
        this.entity = entity;
        this.area = entity.getArea();
        this.bukkitWorld = Bukkit.getWorld(entity.world.dataManager.getUUID());
    }

    @Override
    public boolean a() {
//        if (!area.contains(new Location(bukkitWorld, entity.locX, entity.locY, entity.locZ))) {
//            var randomLocation = RandomUtil.getRandomElement(area.getBlocks());
//            entity.getNavigation().a(
//                    randomLocation.getX(), randomLocation.getY(), randomLocation.getZ());
//        }

        System.out.println(entity.getX() + " " + entity.getY() + " " + entity.getZ());

        return true;
    }

}
