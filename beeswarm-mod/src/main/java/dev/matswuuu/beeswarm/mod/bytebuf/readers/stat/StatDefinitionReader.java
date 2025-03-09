package dev.matswuuu.beeswarm.mod.bytebuf.readers.stat;

import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.data.stat.StatDefinition;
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
public class StatDefinitionReader implements ByteBufReader<StatDefinition> {

    @Override
    public Class<?> getType() {
        return StatDefinition.class;
    }

    @Override
    public StatDefinition read(ByteBufReadContext context, AdvancedByteBuf object) {
        val name = object.readString();
        val defaultValue = object.readFloat();
        val countable = object.readBoolean();
        return new StatDefinition(name, defaultValue, countable);
    }

}
