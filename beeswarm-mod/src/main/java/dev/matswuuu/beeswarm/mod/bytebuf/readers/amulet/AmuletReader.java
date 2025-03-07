package dev.matswuuu.beeswarm.mod.bytebuf.readers.amulet;

import dev.matswuuu.beeswarm.mod.data.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.service.amulet.AmuletService;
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

        new Amulet(type, amuletName, amuletService.getAmuletsCount());

        return null;
    }

}
