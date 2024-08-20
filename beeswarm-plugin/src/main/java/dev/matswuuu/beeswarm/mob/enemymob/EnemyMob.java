package dev.matswuuu.beeswarm.mob.enemymob;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemymob.reward.ItemReward;
import dev.matswuuu.beeswarm.mob.enemymob.deserializer.ProbabilityItemMapDeserializer;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.EntityLiving;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class EnemyMob extends AbstractMob {

    @Builder.Default
    int entityTypeId = EntityType.ARMOR_STAND.typeId;
    int level;
    int damage;
    int battlePoints;
    int respawnCooldown;
    int honeyReward;
    @JsonDeserialize(using = ProbabilityItemMapDeserializer.class)
    ProbabilityMap<ItemReward> itemReward;
    boolean saveHealth;
    @Builder.Default
    double scale = 1;

    @NonFinal
    int maxHealth;
    @NonFinal
    int health;
    @NonFinal
    long timeCreated;
    @NonFinal
    boolean alive;

    public EntityEnemyMob createEntity(Location location) {
        entity = EntityEnemyMob.builder()
                .spawnLocation(location)
                .enemyMob(this)
                .build();
        var craftWorld = ((CraftWorld) location.getWorld());
        craftWorld.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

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

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth) health = maxHealth;
    }

    public static abstract class EnemyMobBuilder<C extends EnemyMob, B extends EnemyMobBuilder<C, B>>
            extends AbstractMobBuilder<C, B> {

        public B level(int level) {
            if (maxHealth > 0 && level > 1) {
                maxHealth = (int) (maxHealth * (level * 0.6));
                health = maxHealth;
            }
            this.level = level;
            return self();
        }

        public B maxHealth(int maxHealth) {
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

