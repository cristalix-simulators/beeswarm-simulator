package dev.matswuuu.beeswarm.mod.bytebuf.readers.amulet;

import dev.matswuuu.beeswarm.mod.glossary.page.amulet.AmuletDefinition;
import dev.matswuuu.beeswarm.mod.service.stat.StatService;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletDefinitionReader implements ByteBufReader<AmuletDefinition> {

    StatService statService;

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
            val minStat = statService.getStat(buffName, min);
            val maxStat = statService.getStat(buffName, max);
            return new AmuletDefinition.Buff(minStat, maxStat);
        });

        return new AmuletDefinition(type, name, buffs);
    }

}
