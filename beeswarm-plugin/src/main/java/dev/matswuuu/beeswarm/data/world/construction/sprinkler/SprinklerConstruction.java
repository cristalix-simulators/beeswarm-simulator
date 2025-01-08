package dev.matswuuu.beeswarm.data.world.construction.sprinkler;

import dev.matswuuu.beeswarm.data.world.construction.WorldConstruction;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;

import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerConstruction extends WorldConstruction {

    UUID ownerId;

    public SprinklerConstruction(Location location, UUID ownerId) {
        super(location.getWorld(), List.of(location.toVector()));
        this.ownerId = ownerId;
    }

    public Location getLocation() {
        return getLocations().getFirst();
    }

}
