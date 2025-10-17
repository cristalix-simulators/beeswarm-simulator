package dev.matswuuu.beeswarm.bee.ability.listener.triangulate;

import org.bukkit.Location;

public record TriangleData(Location tokenLoc,
                           long removeTime,
                           int pollenPerBlock) {

}
