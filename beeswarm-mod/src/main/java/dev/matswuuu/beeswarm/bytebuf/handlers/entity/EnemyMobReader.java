package dev.matswuuu.beeswarm.bytebuf.handlers.entity;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.xdark.clientapi.entity.EntityLivingBase;
import ru.cristalix.enginex.Enginex;

public class EnemyMobReader implements ByteBufReader<EnemyMob> {

    @Override
    public Class<?> getType() {
        return EnemyMob.class;
    }
    
    @Override
    public EnemyMob read(ByteBufReadContext context, AdvancedByteBuf source) {
        return EnemyMob.builder()
                .uuid(source.readUUID())
                .width(source.readFloat())
                .height(source.readFloat())
                .texture(source.readItem())
                .scale(source.readDouble())
                .textureLocation(source.readString())
                .originalEntity((EntityLivingBase) Enginex.getWorld().getEntity(source.readInt()))
                .build();

    }
    
}
