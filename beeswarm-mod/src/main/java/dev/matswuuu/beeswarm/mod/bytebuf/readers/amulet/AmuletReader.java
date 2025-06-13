package dev.matswuuu.beeswarm.mod.bytebuf.readers.amulet;

import dev.matswuuu.beeswarm.mod.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.amulet.AmuletService;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletReader implements ByteBufReader<Amulet> {

    AmuletService amuletService;

    @Override
    public Class<?> getType() {
        return Amulet.class;
    }

    @Override
    public Amulet read(ByteBufReadContext context, AdvancedByteBuf byteBuf) {
        val type = byteBuf.readString();
        val amuletName = byteBuf.readString();
        val receivedTime = byteBuf.readLong();
        val stats = context.readCollection(byteBuf, Stat.class);
        val level = byteBuf.readInt();

        return Amulet.builder()
                .type(type)
                .name(amuletName)
                .receivedTime(receivedTime)
                .stats(stats)
                .index(amuletService.getAmuletIndex(type))
                .level(level)
                .build();
    }

}
