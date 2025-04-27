package dev.matswuuu.beeswarm.entity.mob.enemy;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.entity.mob.MobType;
import dev.matswuuu.beeswarm.entity.mob.enemy.deserializer.ProbabilityItemMapDeserializer;
import dev.matswuuu.beeswarm.entity.mob.enemy.reward.ItemReward;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class EnemyMob extends AbstractMob<EntityEnemyMob> {

    int damage;
    int battlePoints;
    int respawnCooldown;
    long honeyReward;
    int basicMaxHealth;
    @JsonDeserialize(using = ProbabilityItemMapDeserializer.class)
    ProbabilityMap<ItemReward> itemReward;
    boolean saveHealth;
    @Builder.Default
    double scale = 1;

    @NonFinal
    int level;
    @NonFinal
    int maxHealth;
    @NonFinal
    int health;
    @NonFinal
    long timeCreated;
    @NonFinal
    boolean alive;

    public void setLevel(int level) {
        this.level = level;
        maxHealth = level > 1 ? (int) (basicMaxHealth * (level * 0.6)) : basicMaxHealth;
        health = maxHealth;
    }

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation, UUID playerId) {
        entity = new EntityEnemyMob(this, spawnLocation);
        entity.getCustomNBT().setUUID(NBTKey.OWNER_ID, playerId);
        spawnEntity(spawnLocation);
        return entity;
    }

    public void setHealth(int health) {
        this.health = health;
        if (entity != null) entity.setHealth(health);
    }

    public ItemStack getTexture() {
        return entityTypeId == EntityType.ARMOR_STAND.typeId ?
                Utils.getProfileSkull("enemy/" + getName()) : new ItemStack();
    }

    public String getTextureLocation() {
        return entityTypeId == EntityType.ARMOR_STAND.typeId ? "" : getName() + "-texture";
    }

    public Location getLocation() {
        if (entity == null) return null;
        return new Location(entity.world.getWorld(), entity.getX(), entity.getY(), entity.getZ());
    }

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth) health = maxHealth;
    }

    public static abstract class EnemyMobBuilder<C extends EnemyMob, B extends EnemyMobBuilder<C, B>>
            extends AbstractMobBuilder<EntityEnemyMob, C, B>  {

        public EnemyMobBuilder() {
            type(MobType.ENEMY);
        }

        public B level(int level) {
            if (maxHealth > 0 && level > 1) {
                maxHealth = (int) (maxHealth * (level * 0.6));
                health = maxHealth;
            }
            this.level = level;
            return self();
        }

        public B maxHealth(int maxHealth) {
            this.basicMaxHealth = maxHealth;
            if (level > 1) maxHealth = (int) (maxHealth * (level * 0.6));
            this.maxHealth = maxHealth;
            this.health = maxHealth;
            return self();
        }

        public B respawnCooldown(int respawnCooldown) {
            this.respawnCooldown = respawnCooldown * 1_000;
            return self();
        }

    }

}

