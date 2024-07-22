package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.matswuuu.sprukkit.util.ItemBuilder;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HiveSlot extends AbstractEntity<HiveSlot> {

    V3 mid;

    public HiveSlot(Location location, ItemStack texture) {
        this.location = location;
        this.mid = location.getV3();
        this.texture = texture;
    }

    @Override
    public void create() {
        super.create();
        entity.scale(1.28, 1.28, 1.28);
    }

}
