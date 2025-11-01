package dev.matswuuu.beeswarm.entity.mob;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.entity.WorldEntity;
import dev.matswuuu.sprukkit.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.Entity;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.springframework.data.annotation.Transient;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractMob<T extends Entity> implements WorldEntity<T> {

    @Builder.Default
    int entityTypeId = EntityType.ARMOR_STAND.typeId;
    UUID uuid = UUID.randomUUID();
    String name;
    double speed;
    float width;
    float height;
    @Builder.Default
    MobType type = MobType.UNKNOWN;

    @JsonIgnore
    @Transient
    @NonFinal
    T entity;

    @Override
    public void spawnEntity(Location spawnLocation) {
        entity.getCustomNBT().setInt(NBTKey.ENTITY_ID, entityTypeId);
        var world = WorldUtil.getNMSWorld(spawnLocation);
        world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }

    public String getOriginalName() {
        return name;
    }

    public String getName() {
        return name.contains("%") ? name.substring(0, name.length() - 2) : name;
    }

    public String getLocalizedName() {
        return I18NPattern.MOB_LOCALIZED_NAME_PATTERN.formatted(getName());
    }

    public Location getLocation() {
        if (entity == null) return null;
        return new Location(entity.world.getWorld(), entity.getX(), entity.getY(), entity.getZ());
    }

}
