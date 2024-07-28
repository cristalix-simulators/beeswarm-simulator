package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.entity.AbstractEntity;
import dev.matswuuu.beeswarm.entity.Location;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EnemyMob<T extends EnemyMob<T>> extends AbstractArmorStandEntity<T> {

    final int maxHealth;

    int health;
    HealthBar healthBar;

    public EnemyMob(UUID uuid, int maxHealth, Location location, double speed,
                    float width, float height, ItemStack texture) {
        super(uuid);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.location = location;
        this.speed = speed;
        this.width = width;
        this.height = height;
        this.texture = texture;
    }

    @Override
    public void create() {
        super.create();
        healthBar = new HealthBar(entity, health, maxHealth);
        WorldContext.add(healthBar);
    }

    @Override
    public void remove() {
        super.remove();
        WorldContext.remove(healthBar);
    }

}
