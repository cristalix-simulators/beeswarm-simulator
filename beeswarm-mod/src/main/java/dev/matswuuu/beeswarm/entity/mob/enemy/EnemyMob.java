package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.*;
import dev.matswuuu.beeswarm.utils.ElementUtil;
import dev.matswuuu.beeswarm.utils.EntityUtil;
import dev.matswuuu.beeswarm.utils.Location;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.event.render.EntitiesRenderPost;
import dev.xdark.clientapi.event.render.EntitiesRenderPre;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.event.render.RenderPass;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.potion.PotionEffect;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.renderer.contexts.WorldPostContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class EnemyMob extends AbstractArmorStandEntity<EnemyMob> implements ServerSideEntity, BedrockModelEntity {

    HealthBar healthBar = new HealthBar(this);
    double scale;
    String textureLocation;
    EntityLivingBase originalEntity;

    @Override
    public void create() {
        val entityProvider = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) entityProvider.newEntity(getRenderEntityId(), world);
        entity.setSmall(true);
        entity.setMarker(true);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        setScale(scale);

        if (texture.getItem().getId() != 0) {
            entity.setAlwaysRenderNameTag(true);
            entity.setCustomNameTag(originalEntity.getCustomNameTag());
            originalEntity.setAlwaysRenderNameTag(false);

            setTexture(texture);
            originalEntity.setInvisible(true);
            world.spawnEntity(entity);
        } else {
            originalEntity.setRenderTexture(ResourceLocation.of("", textureLocation));
        }

        setLocation(EntityUtil.getEntityLocation(originalEntity));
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

    public float getHealth() {
        return originalEntity.getHealth();
    }

    public float getMaxHealth() {
        return originalEntity.getMaxHealth();
    }

}
