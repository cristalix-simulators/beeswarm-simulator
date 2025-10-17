package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.BedrockEntity;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.event.EventMob;
import dev.matswuuu.beeswarm.data.reward.AbstractReward;
import dev.matswuuu.sprukkit.util.boundingbox.AxisAlignedBB;
import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RogueViciousBee extends EnemyMob implements BedrockEntity, EventMob {

    Map<UUID, Integer> dealtDamageMap = new HashMap<>();
    Set<UUID> activePlayers = new HashSet<>();
    BoundingBox area;
    String fieldName;

    String modelPath;
    double[] boundingBox;

    boolean gifted;
    double founderRewardPercent;
    List<AbstractReward> giftedReward;
    UUID founderId;

    @Setter
    @NonFinal
    long nextSpikes;

    @Override
    public EntityEnemyMob createEntity(Location spawnLocation, UUID playerId) {
        var mid = switch (area) {
            case AxisAlignedBB axisAlignedBB -> axisAlignedBB.getCenter();
            case CylinderBB cylinderBB -> cylinderBB.getMid();
            default -> throw new IllegalStateException("Unexpected value: %s".formatted(area.getClass()));
        };

        entity = new EntityRogueViciousBee(this, mid, spawnLocation);
        spawnEntity(spawnLocation);
        return entity;
    }

    @Override
    public String getModelPath() {
        return modelPath;
    }

    @Override
    public double[] getBoundingBox() {
        return boundingBox;
    }

    @Override
    public @NotNull BoundingBox getArea() {
        return area;
    }

    @Override
    public @NotNull Set<UUID> getActivePlayers() {
        return activePlayers;
    }

    @Override
    public @NotNull Map<UUID, Integer> getDealtDamageMap() {
        return dealtDamageMap;
    }

}
