package org.matswuuu.entity.publicmob.firefly;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.publicmob.PublicMob;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Firefly extends PublicMob {
    boolean intersected;
    boolean day;

    protected Firefly(UUID uuid, ItemStack texture) {
        super(uuid, 0.02, texture, 2, 2);
        entity.teleport(0, 150, 0);
    }
}
