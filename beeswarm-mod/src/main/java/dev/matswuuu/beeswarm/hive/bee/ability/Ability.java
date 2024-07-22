package dev.matswuuu.beeswarm.hive.bee.ability;

import dev.xdark.clientapi.item.ItemStack;
import dev.matswuuu.sprukkit.entity.token.Token;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

public final class Ability extends Token {

    public Ability(UUID tokenUuid, String world, ItemStack texture,
                   double x, double y, double z) {
        super(tokenUuid, world, texture, x, y, z);
    }

    @Override
    public V3 getEntityV3() {
        return entity == null ? new V3(x, y, z) : super.getEntityV3();
    }

}
