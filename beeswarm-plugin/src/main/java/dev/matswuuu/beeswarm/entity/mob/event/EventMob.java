package dev.matswuuu.beeswarm.entity.mob.event;

import dev.matswuuu.sprukkit.util.boundingbox.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface EventMob {

    @NotNull
    BoundingBox getArea();

    @NotNull
    Set<UUID> getActivePlayers();

    @NotNull
    Map<UUID, Integer> getDealtDamageMap();

}
