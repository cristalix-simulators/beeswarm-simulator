package dev.matswuuu.beeswarm.flame;

import dev.matswuuu.beeswarm.world.ElementWorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FlameService implements Manager {

    Set<Flame> flames = new HashSet<>();
    ParticleSystem particleSystem = new ParticleSystem();

    @NonFinal
    int i;

    @Override
    public void initialize() {
        WorldContext.add(particleSystem);
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(GameTickPre.class, event -> {
            if (i == 2) {
                i = 1;

                val current = System.currentTimeMillis();
                val zone = new PointParticleZone(new V3());
                flames.removeIf(flame -> {
                    particleSystem.spawnParticles(flame.getParticleData(), zone, flame.getPos(), 1);
                    return current > flame.getRemoveTime();
                });
            } else {
                i++;
            }
        });
        particleSystem.registerEvent(ElementWorldChangeEvent.class, event -> flames.clear());
    }

    public void spawnFlame(Flame flame) {
        flames.add(flame);
    }

}
