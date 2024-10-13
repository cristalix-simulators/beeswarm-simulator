package dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.enemy;

import dev.matswuuu.beeswarm.mod.entity.mob.enemy.antchallenge.Lawnmower;
import dev.matswuuu.beeswarm.mod.world.WorldManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.EntityUtil;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LawnmowerReader implements ByteBufReader<Lawnmower> {

    WorldManager worldManager;

    @Override
    public Class<?> getType() {
        return Lawnmower.class;
    }
    
    @Override
    public Lawnmower read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val width = source.readFloat();
        val height = source.readFloat();
        val texture = source.readItem();
        val scale = source.readDouble();
        val originalEntity = (EntityLivingBase) Enginex.getWorld().getEntity(source.readInt());

        return Lawnmower.builder()
                .uuid(uuid)
                .width(width)
                .height(height)
                .texture(texture)
                .scale(scale)
                .location(EntityUtil.getEntityLocation(worldManager.getWorldName(), originalEntity))
                .originalEntity(originalEntity)
                .build();
    }
    
}
