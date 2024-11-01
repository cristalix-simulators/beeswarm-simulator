package dev.matswuuu.beeswarm.mod.bytebuf.readers.entity.enemy;

import dev.matswuuu.beeswarm.mod.data.entity.enemy.area.AreaMob;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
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
public class AreaMobReader implements ByteBufReader<AreaMob> {

    @AutowiredBean
    WorldService worldService;

    @Override
    public Class<?> getType() {
        return AreaMob.class;
    }
    
    @Override
    public AreaMob read(ByteBufReadContext context, AdvancedByteBuf source) {
        val uuid = source.readUUID();
        val width = source.readFloat();
        val height = source.readFloat();
        val texture = source.readItem();
        val scale = source.readDouble();
        val textureLocation = source.readString();
        val originalEntity = (EntityLivingBase) Enginex.getWorld().getEntity(source.readInt());

        return AreaMob.builder()
                .uuid(uuid)
                .width(width)
                .height(height)
                .texture(texture)
                .scale(scale)
                .location(EntityUtil.getEntityLocation(worldService.getWorldName(), originalEntity))
                .textureLocation(textureLocation)
                .originalEntity(originalEntity)
                .build();

    }
    
}
