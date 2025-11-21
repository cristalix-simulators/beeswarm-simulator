package dev.matswuuu.beeswarm.bee.ability.listener.triangulation;

import dev.matswuuu.beeswarm.hive.bee.ability.triangulate.TriangulationAbility;
import org.bukkit.Location;

public record TriangulationData(Location tokenLoc,
                                TriangulationAbility ability,
                                long removeTime,
                                int pollenPerBlock) {

}
