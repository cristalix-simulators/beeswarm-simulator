package org.matswuuu.entity.publicmob;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PublicMob extends AbstractEntity {
    final List<V3> targets = new ArrayList<>();

    V3 lastLoc;

    protected PublicMob(UUID uuid, double speed, ItemStack texture, float width, float height) {
        super(uuid, speed, texture, width, height);
    }

    @Override
    public void createEntity() {
        super.createEntity();

        if (lastLoc == null) lastLoc = new V3(0, 100, 0);
        entity.teleport(lastLoc.getX(), lastLoc.getY(), lastLoc.getZ());
    }
}
