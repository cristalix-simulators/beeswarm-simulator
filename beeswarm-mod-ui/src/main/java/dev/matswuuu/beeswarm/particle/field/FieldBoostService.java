package dev.matswuuu.beeswarm.particle.field;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.settings.Settings;
import dev.matswuuu.beeswarm.settings.SettingsService;
import dev.matswuuu.beeswarm.settings.SettingsServiceImpl;
import dev.matswuuu.beeswarm.world.WorldService;
import dev.matswuuu.beeswarm.world.event.WorldChangeEvent;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.annotations.JsonParticleData;
import gg.cristalix.particle.system.zone.PointParticleZone;
import gg.cristalix.particle.system.zone.SphereParticleZone;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.enginex.math.V3;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FieldBoostService implements Manager {

    Map<String, FieldParticleData> fieldParticleMap = new HashMap<>();
    SettingsServiceImpl settingsService;
    WorldService worldService;

    @JsonParticleData("/particles/field-boost.json")
    @NonFinal
    ParticleData particleData;

    private void add(AdvancedByteBuf data) {
        val world = data.readString();
        val fieldName = data.readString();
        val radius = data.readDouble() + 1;
        val zone = SphereParticleZone.createXZ(radius);
        val x = data.readInt();
        val y = data.readInt() + 1;
        val z = data.readInt();
        val location = new Location(world, x, y, z);

        val fieldData = new FieldParticleData(location, zone);
        fieldParticleMap.compute(fieldName, (key, existing) -> {
            if (existing == null) {
                return fieldData;
            } else {
                existing.setBoostsAmount(existing.getBoostsAmount() + 1);
                return existing;
            }
        });
    }

    private void remove(String fieldName) {
        val field = fieldParticleMap.get(fieldName);
        val amount = field.getBoostsAmount() - 1;
        field.setBoostsAmount(amount);

        if (amount == 0) {
            fieldParticleMap.remove(fieldName);
        }
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                MessageChannel.FIELD_BOOST_ADD,
                this::add
        );
        modTransferManager.registerChannel(
                MessageChannel.FIELD_BOOST_REMOVE,
                String.class, this::remove
        );
    }

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        Enginex.registerEvent(GameLoop.class, event -> {
            val index = settingsService.getInt(Settings.FIELD_BOOST_PARTICLES);
            val particles = Settings.getParticlesAmount(6, index);
            if (particles == 0) return;

            val currentWorld = worldService.getWorldName();
            for (val field : fieldParticleMap.values()) {
                val location = field.getLocation();
                if (!location.getWorld().equals(currentWorld)) continue;

                particleSystem.spawnParticles(particleData, field.getParticleZone(), location.getV3(), particles);
            }
        });
    }

}
