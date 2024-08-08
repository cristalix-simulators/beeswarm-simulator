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
        return new Badge(source.readString(), source.readString(), source.readString())
                .setBuffPercent(source.readInt())
                .setCompleted(source.readLong())
                .setRequired(source.readDouble())
                .setRank(source.readString());
    }

}
