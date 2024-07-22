package dev.matswuuu.beeswarm.entity.mob.publicmob;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import dev.matswuuu.sprukkit.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class PublicMob extends AbstractEntity {

    final List<V3> targets = new ArrayList<>();

    V3 lastLoc;

    protected PublicMob(UUID uuid, String world, double speed, ItemStack texture, float width, float height) {
        super(uuid, world, speed, texture, width, height);
    }

    @Override
    public void createEntity() {
        super.createEntity();

        if (lastLoc == null)
            lastLoc = new V3(0, 100, 0);

        entity.teleport(lastLoc.getX(), lastLoc.getY(), lastLoc.getZ());
    }

}
