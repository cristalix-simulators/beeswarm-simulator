package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.Collidable;
import lombok.Value;
import net.minecraft.server.v1_12_R1.AxisAlignedBB;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public record SummonSpike(Field field, Entity entity) implements Collidable {

    @Override
    public @NotNull Location getLocation() {
        return entity.getLocation();
    }

    @Override
    public @NotNull AxisAlignedBB getBoundingBox() {
        var location = entity.getLocation();
        var x = location.getX();
        var y = location.getY();
        var z = location.getZ();
        var side = 0.5;
        return new AxisAlignedBB(
                x - side, y - side, z - side,
                x + side, y + side, z + side
        );
    }

}
