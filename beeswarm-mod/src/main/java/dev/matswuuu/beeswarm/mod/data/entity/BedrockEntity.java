package dev.matswuuu.beeswarm.mod.data.entity;

import dev.matswuuu.beeswarm.mod.element.entity.enemy.HealthBar;
import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.potion.PotionEffect;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.model.WorldBedrockModel;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BedrockEntity extends WorldBedrockModel implements ClientEntity {

    // Entity#setInvisible не работает
    private static final Entity HIDDEN_ENTITY = Enginex.getClientApi().entityProvider()
            .newEntity(EntityProvider.ARMOR_STAND, Enginex.getWorld());

    static {
        HIDDEN_ENTITY.setInvisible(true);
    }

    @Getter
    Entity entity;
    HealthBar healthBar;

    @NonFinal
    String currentAnimation = "idle";

    public BedrockEntity(EntityLivingBase entity) {
        super(entity.getCustomNbt().getString("bss-model"));
        this.entity = entity;

        entity.setRenderingEntity(HIDDEN_ENTITY);

        val nbt = entity.getCustomNbt();

        if (nbt.hasKey("health-bar")) {
            healthBar = new HealthBar(entity);
            WorldContext.add(healthBar);
        } else {
            healthBar = null;
        }

        if (nbt.hasKey("scale")) {
            val scale = nbt.getDouble("scale");
            setScale(scale);

//            val entityScale = scale * 0.34;
//            entity.scale(entityScale, entityScale, entityScale);
        }

        setWorldRenderDistance(-1);
        setFrustumCulling(false);
        setOrigin(new V3(0.5, 0, 0.5));

        WorldContext.add(this);
    }

    private double interpolate(double current, double last) {
        return (current - last) * Enginex.getRenderPartialTicks() + last;
    }

    protected void registerEvents() {
        super.registerEvents();

        registerEvent(PreRenderEvent.class, event -> {
            val x = interpolate(entity.getX(), entity.getLastX());
            val y = interpolate(entity.getY(), entity.getLastY());
            val z = interpolate(entity.getZ(), entity.getLastZ());
            setPos(x, y, z);
            setRotation(0, entity.getRotationYaw(), 0);
        });
        registerEvent(PreTickEvent.class, event -> {
            val nbt = entity.getCustomNbt();
            if (!nbt.hasKey("bss-animation")) return;

            val animation = nbt.getString("bss-animation");
            if (!animation.equals(currentAnimation)) {
                currentAnimation = animation;
                setAnimation(animation);
            }
        });
    }

    @Override
    public void remove() {
        WorldContext.remove(this, healthBar);
    }

}
