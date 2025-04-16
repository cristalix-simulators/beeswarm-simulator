package dev.matswuuu.beeswarm.mod.bytebuf.readers.amulet;

import dev.matswuuu.beeswarm.mod.amulet.service.AmuletService;
import dev.matswuuu.beeswarm.mod.data.entity.amulet.Amulet;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.screen.glossary.page.amulet.AmuletDefinition;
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

import java.util.ArrayList;

@Component
public class AmuletDefinitionReader implements ByteBufReader<AmuletDefinition> {

    @Override
    public Class<?> getType() {
        return AmuletDefinition.class;
    }

    @Override
    public AmuletDefinition read(ByteBufReadContext context, AdvancedByteBuf byteBuf) {
        val type = byteBuf.readString();
        val name = byteBuf.readString();
            val buffs = byteBuf.readCollection(new ArrayList<>(), data -> {
            val buffName = data.readString();
            val min = data.readFloat();
            val max = data.readFloat();
            return new AmuletDefinition.Buff(buffName, min, max);
        });

        return new AmuletDefinition(type, name, buffs);
    }

}
