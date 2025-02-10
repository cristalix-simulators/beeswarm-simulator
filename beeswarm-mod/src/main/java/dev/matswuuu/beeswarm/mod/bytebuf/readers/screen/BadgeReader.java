package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.mod.screen.badge.Badge;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

@Component
public class BadgeReader implements ByteBufReader<Badge> {

    @Override
    public Class<?> getType() {
        return Badge.class;
    }

    @Override
    public Badge read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new Badge(source.readString(), source.readString(), source.readString());
    }

}
