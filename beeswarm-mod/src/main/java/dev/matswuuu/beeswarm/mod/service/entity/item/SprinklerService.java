package dev.matswuuu.beeswarm.mod.service.entity.item;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.particle.SprinklerParticleData;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.event.settings.option.SettingsOptionValueChangedEvent;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.service.world.WorldService;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.particle.system.ParticleSystem;
import gg.cristalix.particle.system.parser.ParticleParser;
import gg.cristalix.particle.system.values.number.DoubleValue;
import gg.cristalix.particle.system.values.number.IntValue;
import gg.cristalix.particle.system.zone.PointParticleZone;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SprinklerService implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(4, Keyboard.KEY_4, "beeswarm.bind.place-sprinkler", "sprinkler");
    Set<SprinklerParticleData> sprinklers = new HashSet<>();
    @AutowiredBean
    WorldService worldService;

    @NonFinal
    int particles;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(SettingsOptionValueChangedEvent.class, event -> {
            val option = event.getOption();
            if (option.getKey().equals("sprinkler-particles"))
                particles = option.getValue().getAsInt();
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.PLACE_SPRINKLER,
                this::placeSprinkler
        );
        modTransferManager.registerChannel(
                ModTransferChannel.DESTROY_SPRINKLER,
                this::destroySprinkler
        );
    }

    @Override
    public void initialize() {
        val particleSystem = new ParticleSystem();
        WorldContext.add(particleSystem);

        val particleData = ParticleParser.parseFromResources("/particle/sprinkler.json");

        Enginex.getClientApi().syncExecutorService().scheduleAtFixedRate(() -> {
            val current = System.currentTimeMillis();
            for (val sprinkler : sprinklers) {
                if (!worldService.getWorldName().equals(sprinkler.getWorld()) ||
                        sprinkler.getNext() > current) continue;

                val velocity = sprinkler.getVelocity();
                val data = particleData.toBuilder()
                        .velocityX(velocity)
                        .velocityZ(velocity)
                        .lifeTicks(sprinkler.getLifeTicks())
                        .build();
                val pos = sprinkler.getPos().clone().subtract(0.5, 0, 0.5);

                particleSystem.spawnParticles(data, new PointParticleZone(1, 1, 1), pos, particles);
                sprinkler.updateTime();
            }
        }, 0, 1, TimeUnit.SECONDS);
    }

    private void placeSprinkler(AdvancedByteBuf data) {
        val world = data.readString();
        val pos = data.readV3();
        val rate = data.readInt();

        val multiplier = (5 - rate) / 5D;
        val velocity = 0.15 + 0.15 * multiplier;
        val velocityValue = new DoubleValue(velocity * -1, velocity);
        val lifeTicks = new IntValue((int) (20 + 2 * multiplier));

        val sprinklerData = new SprinklerParticleData(world, pos, velocityValue, lifeTicks, rate * 1_000L);
        sprinklers.add(sprinklerData);
    }

    private void destroySprinkler(AdvancedByteBuf data) {
        val world = data.readString();
        val x = data.readInt();
        val y = (double) data.readInt();
        val z = data.readInt();

        sprinklers.removeIf(v -> {
            val pos = v.getPos();
            return v.getWorld().equals(world) &&
                    pos.getX() == x &&
                    pos.getY() == y &&
                    pos.getZ() == z;
        });
    }

    @Override
    public void onPress() {
        CommandUtils.sendCommand("placesprinkler");
    }
}
