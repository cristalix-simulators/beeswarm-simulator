package dev.matswuuu.beeswarm.entity.gumdrop;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.ald.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.RandomIntValue;
import gg.cristalix.particle.system.values.RandomPatternColorValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.V3;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class GumdropManager implements Manager {

    final List<Integer> ids = Arrays.asList(2, 5, 10);

    final SettingsServiceImpl settingsService;

    ParticleData particleData = ParticleData.builder()
            .size(new StableDoubleValue(0.07))
            .sizeYCurve(
                    Curve.builder()
                            .addPoint(0, 3)
                            .addPoint(0.25, 2)
                            .addPoint(0.65, 1)
                            .addPoint(1, 0)
                            .build()
            )
            .velocityX(new RandomDoubleValue(-0.085, 0.085))
            .velocityY(new RandomDoubleValue(0, 0.17))
            .velocityZ(new RandomDoubleValue(-0.085, 0.085))
            .velocityXCurve(
                    Curve.builder()
                            .addPoint(0, 0)
                            .addPoint(0.2, 0)
                            .addPoint(0.3, 0.7)
                            .addPoint(0.4, 0.9)
                            .addPoint(0.6, 1.3)
                            .addPoint(0.7, 1.5)
                            .addPoint(0.8, 2)
                            .addPoint(1, 3)
                            .build()
            )
            .velocityZCurve(
                    Curve.builder()
                            .addPoint(0, 0)
                            .addPoint(0.2, 0)
                            .addPoint(0.3, 0.7)
                            .addPoint(0.4, 0.9)
                            .addPoint(0.6, 1.3)
                            .addPoint(0.7, 1.5)
                            .addPoint(0.8, 2)
                            .addPoint(1, 3)
                            .build()
            )
            .lookAtPlayer(true)
            .lifeTicks(new RandomIntValue(5, 10))
            .rotation(new RandomDoubleValue(0, 360))
            .color(new RandomPatternColorValue(
                    Palette.PINK_LIGHT,
                    Palette.GREEN_LIGHT
            ))
            .textureStorage(new RandomTexture(
                    ParticleTextures.GENERIC_1,
                    ParticleTextures.GENERIC_3,
                    ParticleTextures.GENERIC_5,
                    ParticleTextures.GENERIC_7
            ))
            .build();
    ParticleSystem particleSystem;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Gumdrop) {
                val index = settingsService.getInt(Settings.GUMDROPS_PARTICLES);
                val particles = Settings.getParticlesAmount(80, index);

                val v3 = entity.getLocation().getV3().add(0.5, 0, 0.5);
                val scale = ((Gumdrop) entity).getScale();
                val zone = new PointParticleZone(new V3());

                particleSystem.spawnParticles(particleData, zone, v3, (int) (scale * particles));
            }
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel(
                MessageChannel.ITEM_GUMDROP_SPAWN,
                V3.class, this::spawn
        );
    }

    @Override
    public void initialize() {
         particleSystem = new ParticleSystem();
         WorldContext.add(particleSystem);
    }

    private void spawn(Collection<V3> v3s) {
        for (val v3 : v3s) {
            val scale = RandomUtils.nextInt(1, 4);
            val gumdrop = Gumdrop.builder()
                    .width(3)
                    .height(3)
                    .texture(ItemStack.of(Item.of(252), 1, RandomUtils.getRandomElement(ids)))
                    .location(new Location(v3))
                    .scale(scale)
                    .build();

            new EntitySpawnEvent<>(gumdrop).call();
        }
    }

}
