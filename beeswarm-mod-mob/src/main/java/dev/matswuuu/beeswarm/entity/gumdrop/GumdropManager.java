package dev.matswuuu.beeswarm.entity.gumdrop;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.EntityDieEvent;
import dev.matswuuu.beeswarm.event.EntitySpawnEvent;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.annotations.JsonParticleData;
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

    @JsonParticleData("/particles/gumdrop.json")
    @NonFinal
    ParticleData particleData;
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
                val zone = new PointParticleZone();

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
