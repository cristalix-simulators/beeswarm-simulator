package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.user.data.User;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

public interface Collidable {

    default boolean isAutoRemove() {
        return true;
    }

    default boolean canCollide(@NotNull User gamePlayer) {
        return true;
    }

    default long getRemoveTime() {
        return -1;
    }

    @NotNull
    default World getWorld() {
        return getLocation().getWorld();
    }

    @NotNull
    Location getLocation();

    @NotNull
    AxisAlignedBB getBoundingBox();

}
