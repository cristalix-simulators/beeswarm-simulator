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
        return Badge.builder()
                .imagePath(source.readString())
                .name(source.readString())
                .localizedName(source.readString())
                .buff(source.readString())
                .buffPercent(source.readInt())
                .completed(source.readLong())
                .required(source.readDouble())
                .rank(source.readString())
                .build();
    }

}
