package dev.matswuuu.beeswarm.mod.service.construction.sprinkler;

import dev.matswuuu.beeswarm.mod.data.entity.construction.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;

import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.annotations.JsonParticleData;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.Collection;
import java.util.HashSet;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerService implements Manager {

    Collection<Sprinkler> sprinklers = new HashSet<>();
    WorldService worldService;

    @JsonParticleData("/particles/sprinkler.json")
    @NonFinal
    ParticleData particleData;

    @NonFinal
    int particles;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(SettingsOptionValueChangedEvent.class, event -> {
            val option = event.getOption();
            if (option.getName().equals(SettingsOption.SPRINKLER_PARTICLES)) {
                val index = option.getValue().getAsInt();
                particles = SettingsOption.getParticlesAmount(140, index);
            }
        });
    }

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        Enginex.getTimerManager().every(1, self -> {
            val current = System.currentTimeMillis();
            for (val v : sprinklers) {
                val sprinkler = v.getParticleData();
                if (!worldService.getWorldName().equals(sprinkler.getWorld()) ||
                        sprinkler.getNext() > current) continue;

                val velocity = sprinkler.getVelocity();
                val data = particleData.toBuilder()
                        .velocityX(velocity)
                        .velocityZ(velocity)
                        .lifeTicks(sprinkler.getLifeTicks())
                        .build();
                val pos = sprinkler.getPos().clone().subtract(1, 0, 1);

                particleSystem.spawnParticles(data, new PointParticleZone(), pos, particles);
                sprinkler.updateTime();
            }
        });
    }

    public void addSprinkler(Sprinkler sprinkler) {
        sprinklers.add(sprinkler);
        new EntitySpawnEvent<>(sprinkler).call();
    }

    public void removeSprinkler(String world, double x, double y, double z) {
        val iterator = sprinklers.iterator();

        while (iterator.hasNext()) {
            val sprinkler = iterator.next();
            val particleData = sprinkler.getParticleData();
            val pos = particleData.getPos();
            if (particleData.getWorld().equals(world) &&
                    pos.getX() == x && pos.getY() == y && pos.getZ() == z) {
                new EntityDieEvent<>(sprinkler).call();
                iterator.remove();
            }
        }
    }

}
