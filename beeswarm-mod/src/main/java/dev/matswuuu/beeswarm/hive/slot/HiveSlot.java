package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlot extends AbstractArmorStandEntity<HiveSlot> {

    V3 mid;

    public HiveSlot(Location location, ItemStack texture) {
        this.location = location;
        this.mid = location.getV3().add(0, 0.45, 0);
        this.texture = texture;
    }

    @Override
    public void create() {
        super.create();
        entity.scale(1.28, 1.28, 1.28);
    }

}
