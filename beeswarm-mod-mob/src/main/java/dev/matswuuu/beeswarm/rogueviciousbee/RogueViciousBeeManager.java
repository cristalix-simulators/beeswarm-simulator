package dev.matswuuu.beeswarm.rogueviciousbee;

import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.beeswarm.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashSet;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RogueViciousBeeManager implements Manager {

    Set<Spike> spikes = new HashSet<>();
    WorldService worldService;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameTickPre.class, event -> {
            val current = System.currentTimeMillis();
            spikes.removeIf(spike -> {
                if (current >= spike.getSpawnTime() && spike.getEntity() == null) {
                    spike.spawnSpike();
                    return false;
                } else if (current >= spike.getRemoveTime()) {
                    spike.removeSpike();
                    WorldContext.remove(spike);
                    return true;
                } else {
                    return false;
                }
            });
        });
    }

    public void addSpikes(Set<Spike> spikes) {
        this.spikes.addAll(spikes);

        val currentWorld = worldService.getWorldName();
        for (val spike : spikes) {
            spike.setEnabled(spike.getWorldName().equals(currentWorld));
            WorldContext.add(spike);
        }
    }

}
