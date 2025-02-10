package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity.token;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ability.Ability;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.Location;
import lombok.val;

@Component
public class AbilityReader implements ByteBufReader<Ability> {

    @Override
    public Class<?> getType() {
        return Ability.class;
    }

    @Override
    public Ability read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val world = source.readString();
        val texture = source.readItem();
        val beeIndex = source.readInt();
        val x = source.readDouble();
        val y = source.readDouble();
        val z = source.readDouble();
        val location = new Location(world, x, y + 0.7, z);

        return Ability.builder()
                .uuid(uuid)
                .width(1.5F)
                .height(1.5F)
                .texture(texture)
                .location(location)
                .originalLocation(location.clone().add(0.2, 0, 0.2))
                .beeIndex(beeIndex)
                .build();
    }

}
