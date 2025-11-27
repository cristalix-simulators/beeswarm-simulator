package dev.matswuuu.beeswarm.flame;

import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import org.bukkit.Location;

import java.util.Set;
import java.util.UUID;

public record Flame(UUID playerId,
                    Location location,
                    double multiplier,
                    Set<FlowerBlock> flowerBlocks,
                    long removeTime) {

}
