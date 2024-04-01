package org.matswuuu.hive.bee.abilities;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.worlditem.WorldItem;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Token extends WorldItem {
    UUID beeUuid;

    public Token(ItemStack texture, UUID uuid, V3 loc, double x, double y, double z, UUID beeUuid) {
        super(texture, uuid, 5, loc, x, y, z);
        this.beeUuid = beeUuid;
    }
}
