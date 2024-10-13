package dev.matswuuu.beeswarm.mod.entity.mob.enemy;

import dev.matswuuu.beeswarm.mod.entity.mob.enemy.element.HealthBar;
import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.entity.BedrockModelEntity;
import dev.matswuuu.beeswarm.mod.entity.ServerSideEntity;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EnemyMob extends AbstractArmorStandEntity<EnemyMob> implements BedrockModelEntity, ServerSideEntity {

    HealthBar healthBar = new HealthBar(this);
    double scale;
    String textureLocation;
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
        setScale(scale);
        entity.setAlwaysRenderNameTag(true);
        entity.setCustomNameTag(originalEntity.getCustomNameTag());
        originalEntity.setAlwaysRenderNameTag(false);

        val item = texture.getItem();
        if (item != null && item.getId() != 0) {
            setTexture(texture);
            originalEntity.setInvisible(true);
            originalEntity.setAlwaysRenderNameTag(false);
        } else {
            originalEntity.setRenderTexture(ResourceLocation.of(textureLocation));
        }

        world.spawnEntity(entity);
        alive = true;

        WorldContext.add(healthBar);
    }

    @Override
    public void remove() {
        super.remove();
        WorldContext.remove(healthBar);
    }

    @Override
    public Entity getRenderEntity() {
        return entity;
    }

}
