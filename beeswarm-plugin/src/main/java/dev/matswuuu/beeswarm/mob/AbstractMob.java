package dev.matswuuu.beeswarm.mob;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.springframework.data.annotation.Transient;

import java.util.UUID;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractMob<T extends Entity> {

    UUID uuid = UUID.randomUUID();
    String name;
    String localizedName;
    String description;
    double speed;
    float width;
    float height;

    @JsonIgnore
    @Transient
    @NonFinal
    T entity;

    abstract public T createEntity(Location spawnLocation);

    public String getOriginalName() {
        return name;
    }

    public String getName() {
        return name.contains("%") ? name.substring(0, name.length() - 2) : name;
    }

}
