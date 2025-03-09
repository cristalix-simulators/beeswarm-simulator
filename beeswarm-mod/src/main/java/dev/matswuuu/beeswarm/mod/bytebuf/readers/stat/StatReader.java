package dev.matswuuu.beeswarm.mod.bytebuf.readers.stat;

import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.service.stat.StatService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class StatReader implements ByteBufReader<Stat> {

    StatService statService;

    @Override
    public Class<?> getType() {
        return Stat.class;
    }

    @Override
    public Stat read(ByteBufReadContext context, AdvancedByteBuf object) {
        val name = object.readString();
        val value = object.readFloat();
        return statService.getStat(name, value);
    }

}
