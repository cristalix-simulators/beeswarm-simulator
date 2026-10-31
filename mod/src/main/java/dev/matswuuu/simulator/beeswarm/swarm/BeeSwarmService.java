package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.transfer.ModTransfer;
import io.netty.buffer.ByteBufInputStream;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the player's own bees, which exist on the server only as data.
 *
 * <p>The server sends the roster ({@link BeeSwarmPayload}) and its tick ({@link BeeClockPayload}),
 * never positions. Every frame each bee is placed where {@link BeeMotion} puts it relative to the
 * player at the tick {@link BeeClock} estimates, which is where the server believes it is.
 */
public class BeeSwarmService implements Bean {

    /**
     * Pets take random ids above -100 000, so these never collide with them.
     */
    private static final int FIRST_ENTITY_ID = -2_000_000;
    /**
     * A longer frame is a hitch, not motion to catch up on.
     */
    private static final double MAX_FRAME_SECONDS = 0.25;

    private final BeeClock clock = new BeeClock();
    private final double[] offset = new double[3];
    private List<SwarmBee> bees = new ArrayList<>();
    private World world;
    private long lastFrameNanos;
    private int nextEntityId = FIRST_ENTITY_ID;

    @Override
    public void init() {
        MessageService.registerListener(ModTransfer.class, BeeClockPayload.CHANNEL, transfer -> {
            BeeClockPayload payload = BeeClockPayload.read(new ByteBufInputStream(transfer.getBuffer()));
            clock.onServerTick(payload.getTick(), System.nanoTime());
        });
        MessageService.registerListener(ModTransfer.class, BeeSwarmPayload.CHANNEL, transfer -> {
            BeeSwarmPayload payload = BeeSwarmPayload.read(new ByteBufInputStream(transfer.getBuffer()));
            clock.onServerTick(payload.getTick(), System.nanoTime());
            setSwarm(payload.getBees());
        });
        Enginex.registerEvent(GameLoop.class, event -> render());
    }

    @Override
    public void destroy() {
        bees.forEach(SwarmBee::remove);
        bees = new ArrayList<>();
    }

    /**
     * Keeps the armor stand of every bee whose slot and model did not change, so a roster update
     * does not make the whole swarm blink.
     */
    private void setSwarm(List<SwarmBeeData> roster) {
        Map<Integer, SwarmBee> previous = new HashMap<>();
        for (SwarmBee bee : bees) {
            previous.put(bee.getData().getSlotId(), bee);
        }

        List<SwarmBee> next = new ArrayList<>(roster.size());
        for (int index = 0; index < roster.size(); index++) {
            SwarmBeeData data = roster.get(index);
            SwarmBee bee = previous.remove(data.getSlotId());
            if (bee != null && bee.getData().equals(data)) {
                bee.setIndex(index);
            } else {
                if (bee != null) {
                    bee.remove();
                }
                bee = new SwarmBee(data, index);
            }
            next.add(bee);
        }

        previous.values().forEach(SwarmBee::remove);
        bees = next;
    }

    private void render() {
        EntityPlayerSP player = Enginex.getPlayer();
        if (player == null || !clock.isSynced() || bees.isEmpty()) return;

        World currentWorld = player.getWorld();
        if (currentWorld != world) {
            bees.forEach(SwarmBee::detach);
            world = currentWorld;
        }

        long now = System.nanoTime();
        double frameSeconds = lastFrameNanos == 0 ? 0 : Math.min((now - lastFrameNanos) / 1.0E9, MAX_FRAME_SECONDS);
        lastFrameNanos = now;

        double tick = clock.now(now);
        float partialTicks = Enginex.getRenderPartialTicks();
        double ownerX = player.getPrevX() + (player.getX() - player.getPrevX()) * partialTicks;
        double ownerY = player.getPrevY() + (player.getY() - player.getPrevY()) * partialTicks;
        double ownerZ = player.getPrevZ() + (player.getZ() - player.getPrevZ()) * partialTicks;

        for (SwarmBee bee : bees) {
            ModelDisplay model = bee.getData().getModelDisplay();
            if (model == null) continue;

            BeeMotion.follow(bee.getData().getSeed(), bee.getIndex(), tick, offset);
            double x = ownerX + offset[0];
            double y = ownerY + offset[1];
            double z = ownerZ + offset[2];
            if (!bee.hasEntity()) {
                bee.attach(spawnEntity(currentWorld, model, x, y, z), x, y, z);
            }
            bee.moveTowards(x, y, z, frameSeconds);
        }
    }

    private FakeEntityArmorStand spawnEntity(World world, ModelDisplay model, double x, double y, double z) {
        FakeEntityArmorStand entity = Enginex.getClientApi().entityProvider().newFakeArmorStand(world);
        entity.setEntityId(nextEntityId--);
        entity.setUniqueId(UUID.randomUUID());
        entity.setNoGravity(true);
        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setSize(0.3F, 0.3F);
        entity.updateCustomNbt(nbt -> {
            nbt.put("bedrockModel2", model.getPath());
            if (model.getTexturePath() != null) {
                nbt.put("bedrockTexture", model.getTexturePath());
            }
            if (model.getAnimation() != null) {
                nbt.put("animation", model.getAnimation());
            }
        });

        double scale = model.getScale();
        if (scale > 0 && scale != 1) {
            entity.scale(scale, scale, scale);
        }
        entity.teleport(x, y, z);
        entity.spawn();
        return entity;
    }

}
