package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.badge.Badge;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class BadgeReader implements ByteBufReader<Badge> {

    @Override
    public Class<?> getType() {
        return Badge.class;
    }

    @Override
    public Badge read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val localizedName = source.readString();
        val buff = source.readString();
        val requirementValues = source.readLongList();
        val buffValues = source.readDoubleList();
        val current = source.readInt();
//        return new Badge(name, localizedName, current, requirementValues, buff, buffValues);
        return null;
    }

}
