package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.ServerSideEntity;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityLivingBase;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Lawnmower extends AbstractArmorStandEntity<Lawnmower> implements ServerSideEntity {

    EntityLivingBase originalEntity;

    @Override
    public void create() {
        val entityProvider = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) entityProvider.newEntity(getEntityId(), world);
        entity.setSmall(true);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        originalEntity.setInvisible(true);
        setTexture(texture);

        world.spawnEntity(entity);
        alive = true;
    }

    @Override
    public double getScale() {
        return 1;
    }

    @Override
    public Entity getRenderEntity() {
        return entity;
    }

}
