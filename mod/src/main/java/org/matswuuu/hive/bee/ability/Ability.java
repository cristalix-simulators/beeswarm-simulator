package org.matswuuu.hive.bee.ability;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.token.Token;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class Ability extends Token {

    boolean collected;

    public Ability(UUID tokenUuid, String world, ItemStack texture,
                   double x, double y, double z) {
        super(tokenUuid, world, texture, x, y, z);

        onEntityDie(e -> collected = true);
    }

    @Override
    public V3 getEntityV3() {
        return entity == null ? new V3(x, y, z) : super.getEntityV3();
    }

}
