package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.utils.Location;
import dev.xdark.clientapi.event.render.EntityRender;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.math.V3;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlot extends AbstractArmorStandEntity<HiveSlot> {

    V3 mid;

    @Override
    public void create() {
        super.create();
        entity.setMarker(true);
        setScale(1.28);
    }

    public static abstract class HiveSlotBuilder<C extends HiveSlot, B extends HiveSlotBuilder<C, B>>
            extends AbstractArmorStandEntityBuilder<HiveSlot, C, B> {

        @Override
        public B location(Location location) {
            super.location(location);
            this.mid = location.getV3().add(0, 0.45, 0);
            return self();
        }

    }

}
