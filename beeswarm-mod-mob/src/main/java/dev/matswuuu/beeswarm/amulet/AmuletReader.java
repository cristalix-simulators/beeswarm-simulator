package dev.matswuuu.beeswarm.amulet;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.Items;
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
        byteBuf.readString();
        val amuletName = byteBuf.readString();
        val texture = ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", amuletName)
                .get();

        return Amulet.builder()
                .name(amuletName)
                .texture(texture)
                .build();
    }

}
