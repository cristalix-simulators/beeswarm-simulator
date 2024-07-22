package dev.matswuuu.beeswarm.bytebuf.handlers;

import dev.matswuuu.beeswarm.badge.Badge;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufReader;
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
        val current = source.readInt();
        val requirementValues = source.readLongList();
        val buff = source.readString();
        val buffValues = source.readDoubleList();

        return new Badge(name, localizedName, current, requirementValues, buff, buffValues);
    }

}
