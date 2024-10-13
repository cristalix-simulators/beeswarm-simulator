package dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.enemy;

import dev.matswuuu.beeswarm.mod.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.entity.mob.enemy.event.EventMob;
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
public class EventMobReader implements ByteBufReader<EnemyMob> {

    WorldManager worldManager;

    @Override
    public Class<?> getType() {
        return EnemyMob.class;
    }
    
    @Override
    public EnemyMob read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val width = source.readFloat();
        val height = source.readFloat();
        val texture = source.readItem();
        val scale = source.readDouble();
        val textureLocation = source.readString();
        val originalEntity = (EntityLivingBase) Enginex.getWorld().getEntity(source.readInt());

        return EventMob.builder()
                .uuid(uuid)
                .width(width)
                .height(height)
                .texture(texture)
                .scale(scale)
                .location(EntityUtil.getEntityLocation(worldManager.getWorldName(), originalEntity))
                .textureLocation(textureLocation)
                .originalEntity(originalEntity)
                .build();

    }
    
}
