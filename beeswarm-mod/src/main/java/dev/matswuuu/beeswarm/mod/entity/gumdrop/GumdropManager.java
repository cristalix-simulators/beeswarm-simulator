package dev.matswuuu.beeswarm.mod.entity.gumdrop;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.entity.item.Gumdrop;
import dev.matswuuu.beeswarm.mod.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.mod.utils.RandomUtils;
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
public class GumdropManager implements Manager {

    final List<Integer> ids = Arrays.asList(2, 5, 10);

    @JsonParticleData("/particles/gumdrop.json")
    @NonFinal
    ParticleData particleData;
    ParticleSystem particleSystem;

    int particles;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(SettingsOptionValueChangedEvent.class, event -> {
            val option = event.getOption();
            if (option.getName().equals(SettingsOption.GUMDROPS_PARTICLES)) {
                val index = option.getValue().getAsInt();
                particles = SettingsOption.getParticlesAmount(80, index);
            }
        });

        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Gumdrop) {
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
