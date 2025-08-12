package dev.matswuuu.beeswarm.flame;

import lombok.Value;
import org.bukkit.Location;

import java.util.UUID;

public record Flame(UUID playerId,
                    Location location,
                    double multiplier,
                    long removeTime) {

}
