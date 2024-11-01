package dev.matswuuu.beeswarm.mod.service.particle.field;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.particle.FieldParticleData;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.parser.ParticleParser;
import gg.cristalix.particle.system.zone.SphereParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldBoostService implements Manager {

    @AutowiredBean
    WorldService worldService;
    Map<String, Map<String, FieldParticleData>> active = new HashMap<>();

    @NonFinal
    ParticleData particleData;
    @NonFinal
    int particles;

    private void add(AdvancedByteBuf data) {
        val world = data.readString();
        val fieldName = data.readString();
        val radius = data.readDouble() + 1;
        val zone = SphereParticleZone.createXZ(radius);
        val x = data.readInt();
        val y = data.readInt() + 1;
        val z = data.readInt();
        val count = (int) (radius * Math.PI * Math.PI);

        val particleSystem = new ParticleSystem()
                .setEnabled(worldService.getWorldName().equals(world));
        particleSystem.spawnParticleRepeat(particleData, zone, new V3(x, y, z), count, particles);
        WorldContext.add(particleSystem);

        val map = active.compute(world, (k, v) -> v == null ? new HashMap<>() : v);
        if (map.containsKey(fieldName)) map.get(fieldName).increaseAmount();
        else map.put(fieldName, new FieldParticleData(particleSystem));
    }

    private void remove(String fieldName) {
        for (val map : active.values()) {
            if (map.containsKey(fieldName)) {
                val fieldParticle = map.get(fieldName);
                fieldParticle.decreaseAmount();
                if (fieldParticle.getAmount() == 0)
                    WorldContext.remove(fieldParticle.getParticleSystem());
            }
        }
    }

    private void onWorldChange(WorldChangeEvent event) {
        val from = event.getFrom();
        val to = event.getTo();

        if (active.containsKey(from))
            for (val fieldParticle : active.get(from).values())
                fieldParticle.getParticleSystem().setEnabled(false);

        if (active.containsKey(to))
            for (val fieldParticle : active.get(to).values())
                fieldParticle.getParticleSystem().setEnabled(true);
    }

    private void onSettingsOptionValueChanged(SettingsOptionValueChangedEvent<?> event) {
        val option = event.getOption();
        if (!option.getKey().equals("field-boost-particles")) return;

        particles = option.getValue().getAsInt();

        for (val v : active.values())
            for (val v2 : v.values())
                v2.getParticleSystem().getTasks().forEach(t -> t.setCount(particles));
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(
                WorldChangeEvent.class, this::onWorldChange);
        eventManager.registerEventHandler(
                SettingsOptionValueChangedEvent.class, this::onSettingsOptionValueChanged);
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.FIELD_BOOST_ADD,
                this::add
        );
        modTransferManager.registerChannel(
                ModTransferChannel.FIELD_BOOST_REMOVE,
                String.class, this::remove
        );
    }

    @Override
    public void initialize() {
        particleData = ParticleParser.parseFromResources("/particle/field-boost.json");
    }

}
