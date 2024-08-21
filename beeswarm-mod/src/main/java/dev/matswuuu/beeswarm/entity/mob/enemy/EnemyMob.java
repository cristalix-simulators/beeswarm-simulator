package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.*;
import dev.matswuuu.beeswarm.entity.mob.enemy.element.HealthBar;
import dev.matswuuu.beeswarm.utils.EntityUtil;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.checkerframework.checker.units.qual.N;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EnemyMob extends AbstractArmorStandEntity<EnemyMob> implements ServerSideEntity, BedrockModelEntity {

    double scale;
    String textureLocation;
    EntityLivingBase originalEntity;

    @NonFinal
    HealthBar healthBar;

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
        if (item != null && item.getId() != 0) setTexture(texture);
        else originalEntity.setRenderTexture(ResourceLocation.of("", textureLocation));

        world.spawnEntity(entity);
        alive = true;

        healthBar = new HealthBar(scale, entity, originalEntity);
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

    public float getHealth() {
        return originalEntity.getHealth();
    }

    public float getMaxHealth() {
        return originalEntity.getMaxHealth();
    }

}
