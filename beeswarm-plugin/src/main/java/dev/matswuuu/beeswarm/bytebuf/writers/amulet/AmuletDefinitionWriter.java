package dev.matswuuu.beeswarm.bytebuf.writers.amulet;

import dev.matswuuu.beeswarm.amulet.configuration.AmuletDefinition;
import dev.matswuuu.beeswarm.amulet.data.Amulet;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AmuletDefinitionWriter implements ByteBufWriter<AmuletDefinition> {

    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, AmuletDefinition source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.write(source.getType())
                .writeString(source.getName());

        var buffs = new ArrayList<AmuletDefinition.Buff>();
        buffs.addAll(source.getGuaranteedBuffs());
        buffs.addAll(source.getPossibleBuffs());

        byteBuf.writeCollection(buffs, buff ->
                byteBuf.writeString(buff.name())
                        .writeFloat(buff.min())
                        .writeFloat(buff.max()));
    }

}
