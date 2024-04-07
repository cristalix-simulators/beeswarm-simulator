package org.matswuuu.entity.cloud;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.List;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Cloud extends AbstractEntity {
    final long created = System.currentTimeMillis();
    final int duration;
    final List<V3> locs;

    V3 target;
    boolean intersected;

    protected Cloud(UUID uuid, ItemStack texture, int duration, List<V3> locs) {
        super(uuid, 0.005, texture, 4, 3);
        this.duration = duration * 1_000;
        this.locs = locs;
    }
}
