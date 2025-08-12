package dev.matswuuu.beeswarm.bubble;

import org.bukkit.Location;

import java.util.UUID;

public record Bubble(UUID playerId,
                    Location location,
                    double multiplier,
                    long removeTime) {

}
