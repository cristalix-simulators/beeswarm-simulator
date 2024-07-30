package dev.matswuuu.beeswarm.mob.enemymob;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.mob.enemymob.reward.ItemReward;
import dev.matswuuu.beeswarm.mob.enemymob.deserializer.ProbabilityItemMapDeserializer;
import dev.matswuuu.beeswarm.utils.probability.ProbabilityMap;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class EnemyMob extends AbstractMob {

    int level;
    int maxHealth;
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
    int health;
    @NonFinal
    long timeCreated;
    @NonFinal
    boolean alive;

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth) health = maxHealth;

        ModTransferManager.get().sendAll("bss:remove_mob", uuid); // todo ??????????
    }

    public static abstract class EnemyMobBuilder<C extends EnemyMob, B extends EnemyMobBuilder<C, B>>
            extends AbstractMobBuilder<C, B> {

        public B maxHealth(int maxHealth) {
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

