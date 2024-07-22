package dev.matswuuu.beeswarm.mob.enemymob;

import dev.matswuuu.beeswarm.mob.AbstractMob;
import dev.matswuuu.beeswarm.utils.ProbabilityMap;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class EnemyMob extends AbstractMob {

    int maxHealth;
    int damage;
    int battlePoints;
    int respawnCooldown;
    int honeyReward;
    ProbabilityMap<ItemReward> itemReward;
    boolean saveHealth;
    double scale;

    @NonFinal
    int health;
    @NonFinal
    long timeCreated = 0;
    @NonFinal
    boolean alive;

    public EnemyMob(String name, String localizedName, String description, int maxHealth, int damage,
                    double speed, float width, float height, int battlePoints, int respawnCooldown,
                    int honeyReward, ProbabilityMap<ItemReward> itemReward, boolean saveHealth, double scale) {
        super(name, localizedName, description, speed, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.damage = damage;
        this.battlePoints = battlePoints;
        this.respawnCooldown = respawnCooldown * 1_000;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
        this.saveHealth = saveHealth;
        this.scale = scale;
    }

    public void restore() {
        timeCreated = 0;
        alive = false;
        if (!saveHealth) health = maxHealth;

        new AdvancedModTransfer()
                .writeUUID(uuid)
                .sendToEveryone("bss:remove_mob");
    }

    public record ItemReward(String itemName, int min, int max) {}

}

