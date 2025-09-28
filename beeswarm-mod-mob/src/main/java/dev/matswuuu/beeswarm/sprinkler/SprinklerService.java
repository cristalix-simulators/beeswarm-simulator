package dev.matswuuu.beeswarm.sprinkler;

import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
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
import java.util.Objects;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerService implements Manager {

    Collection<Sprinkler> sprinklers = new HashSet<>();
    WorldService worldService;
    SettingsServiceImpl settingsService;

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        Enginex.getTimerManager().every(1, self -> {
            val index = settingsService.getInt(Settings.SPRINKLER_PARTICLES);
            val particles = Settings.getParticlesAmount(140, index);
            if (particles == 0) return;

            val currentWorld = worldService.getWorldName();
            val current = System.currentTimeMillis();
            for (val sprinkler : sprinklers) {
                if (sprinkler.getNext() > current) continue;
                val location = sprinkler.getLocation();
                if (!location.getWorld().equals(currentWorld)) continue;

                val velocity = sprinkler.getVelocity();
                val data = ParticleData.builder()
                        .size(new StableDoubleValue(0.3))
                        .velocityX(velocity)
                        .velocityZ(velocity)
                        .rotation(new RandomDoubleValue(0, 360))
                        .lookAtPlayer(true)
                        .lifeTicks(sprinkler.getLifeTicks())
                        .textureStorage(new RandomTexture(
                                ParticleTextures.BUBBLE_POP_0,
                                ParticleTextures.BUBBLE_POP_1
                        ))
                        .build();
                val pos = location.getV3().clone().add(0, 2.25, 0);

                particleSystem.spawnParticles(data, new PointParticleZone(new V3()), pos, particles);
                sprinkler.updateTime();
            }
        });
    }

    public void addSprinkler(Sprinkler sprinkler) {
        sprinklers.add(sprinkler);
        new EntitySpawnEvent<>(sprinkler).call();
    }

    public void removeSprinkler(String world, double x, double y, double z) {
        val hashId = Objects.hash(world, x, y, z);

        val iterator = sprinklers.iterator();
        while (iterator.hasNext()) {
            val sprinkler = iterator.next();
            if (sprinkler.getHashId() == hashId) {
                new EntityDieEvent<>(sprinkler).call();
                iterator.remove();
            }
        }
    }

}
