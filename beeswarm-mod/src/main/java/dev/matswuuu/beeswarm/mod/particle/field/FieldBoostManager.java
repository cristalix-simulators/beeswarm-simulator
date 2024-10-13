package dev.matswuuu.beeswarm.mod.particle.field;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.world.WorldManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import gg.cristalix.particle.system.Curve;
import gg.cristalix.particle.system.ParticleData;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.texture.ParticleTextures;
import gg.cristalix.particle.system.texture.RandomTexture;
import gg.cristalix.particle.system.values.RandomDoubleValue;
import gg.cristalix.particle.system.values.StableDoubleValue;
import gg.cristalix.particle.system.values.StableIntValue;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldBoostManager implements Manager {

    WorldManager worldManager = ManagerInjector.getInstance().get(WorldManager.class);

    Map<String, Map<String, FieldParticle>> active = new HashMap<>();
    ParticleData particle = ParticleData.builder()
            .size(new StableDoubleValue(0.1))
            .velocityY(new StableDoubleValue(0.005))
            .rotationZ(new RandomDoubleValue(0, 360))
            .rotationZVelocity(new RandomDoubleValue(-2, 2))
            .rotationZVelocityCurve(
                    Curve.builder()
                            .addPoint(0, 1)
                            .addPoint(0.5, -1)
                            .addPoint(1, 1)
                            .build()
            )
            .lookAtPlayer(true)
            .lifeTicks(new StableIntValue(25))
            .textureStorage(new RandomTexture(
                    ParticleTextures.SNOW_0,
                    ParticleTextures.SNOW_1,
                    ParticleTextures.SNOW_2
            ))
            .build();

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(WorldChangeEvent.class, event -> {
            val from = event.getFrom();
            val to = event.getTo();

            if (active.containsKey(from))
                for (val fieldParticle : active.get(from).values())
                    fieldParticle.getParticleSystem().setEnabled(false);

            if (active.containsKey(to))
                for (val fieldParticle : active.get(to).values())
                    fieldParticle.getParticleSystem().setEnabled(true);
        });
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

    private void add(AdvancedByteBuf data) {
        val world = data.readString();
        val fieldName = data.readString();
        val radius = data.readDouble() + 1;
        val zone = new WorldCircleParticleZone(radius);
        val x = data.readInt();
        val y = data.readInt() + 1;
        val z = data.readInt();
        val count = (int) (radius * Math.PI * Math.PI);

        val particleSystem = new ParticleSystem()
                .setEnabled(worldManager.getWorldName().equals(world));
        particleSystem.spawnParticleRepeat(particle, zone, new V3(x, y, z), count, 20);
        WorldContext.add(particleSystem);

        val map = active.compute(world, (k, v) -> v == null ? new HashMap<>() : v);
        if (map.containsKey(fieldName)) map.get(fieldName).increaseAmount();
        else map.put(fieldName, new FieldParticle(particleSystem));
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

}
