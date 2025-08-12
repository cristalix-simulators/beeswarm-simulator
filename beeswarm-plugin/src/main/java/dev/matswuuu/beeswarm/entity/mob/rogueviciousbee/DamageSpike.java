package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.Collidable;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DamageSpike implements Collidable {

    Location location;
    long spawnTime;
    long removeTime;

    @Override
    public boolean isAutoRemove() {
        return false;
    }

    @Override
    public boolean canCollide(@NotNull User gamePlayer) {
        return System.currentTimeMillis() >= spawnTime;
    }

    @Override
    public long getRemoveTime() {
        return removeTime;
    }

    @Override
    public @NotNull Location getLocation() {
        return location;
    }

    @Override
    public @NotNull AxisAlignedBB getBoundingBox() {
        var x = location.getX();
        var y = location.getY();
        var z = location.getZ();
        var side = 0.5;
        return new AxisAlignedBB(
                x - side, y - 2, z - side,
                x + side, y + 2, z + side
        );
    }

}
