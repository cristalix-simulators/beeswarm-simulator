package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import dev.xdark.clientapi.entity.FakeEntityLiving;
import dev.xdark.clientapi.entity.FakeEntityLivingBase;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import gg.cristalix.enginex.Enginex;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Draws the player's own bees, which exist on the server only as data.
 *
 * <p>The server sends the roster ({@link BeeSwarmPayload}), its tick ({@link BeeClockPayload}) and
 * the flights of bees it sends somewhere ({@link BeeFlightPayload}), never a stream of positions.
 * Every frame each bee is placed where {@link BeeMotion} puts it relative to the player at the tick
 * {@link BeeClock} estimates, which is where the server believes it is.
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
    private final double[] position = new double[3];
    private final double[] mobPosition = new double[3];
    /**
     * The x and z an attacking bee faces, see {@link #locateTarget}.
     */
    private final double[] faceAt = new double[2];
    /**
     * key = slot id
     */
    private final Map<Integer, BeeFlight> flights = new HashMap<>();
    /**
     * Where each entity a flight's waypoints move with was last drawn, so a bee beside a mob that
     * just despawned stays put until the server calls it back instead of jumping to where the strike
     * was planned. Only entities asked for this frame are kept.
     * <p>
     * key = entity id
     */
    private final Map<Integer, double[]> entityPositions = new HashMap<>();
    private final Set<Integer> trackedThisFrame = new HashSet<>();
    private final EntityTracker entityTracker = this::locateEntity;
    private List<SwarmBee> bees = new ArrayList<>();
    private World world;
    private float partialTicks;
    private long lastFrameNanos;
    private int nextEntityId = FIRST_ENTITY_ID;

    @Override
    public void init() {
        MessageService.registerListener(
                BeeClockPayload.class, BeeClockPayload.CHANNEL,
                payload -> clock.onServerTick(payload.getTick(), System.nanoTime())
        );
        MessageService.registerListener(
                BeeSwarmPayload.class, BeeSwarmPayload.CHANNEL,
                payload -> {
                    clock.onServerTick(payload.getTick(), System.nanoTime());
                    setSwarm(payload.getBees());
                }
        );
        MessageService.registerListener(
                BeeFlightPayload.class, BeeFlightPayload.CHANNEL,
                payload -> {
                    clock.onServerTick(payload.getTick(), System.nanoTime());
                    setFlights(payload.getFlights());
                }
        );
        Enginex.registerEvent(GameLoop.class, event -> render());
    }

    @Override
    public void destroy() {
        bees.forEach(SwarmBee::remove);
        bees = new ArrayList<>();
        flights.clear();
    }

    /**
     * Where the bee in the slot is drawn, at its feet, as of the last frame. Render thread only.
     *
     * @return {@code false} if the slot holds no drawn bee, leaving {@code out} unchanged
     */
    public boolean getBeePosition(int slotId, double[] out) {
        for (SwarmBee bee : bees) {
            if (bee.getData().getSlotId() != slotId) continue;
            if (!bee.hasEntity()) return false;

            out[0] = bee.getX();
            out[1] = bee.getY();
            out[2] = bee.getZ();
            return true;
        }
        return false;
    }

    /**
     * Keeps the armor stand of every bee whose slot and model did not change, so a roster update
     * does not make the whole swarm blink. Flights of bees that left the swarm are dropped.
     */
    private void setSwarm(List<SwarmBeeData> roster) {
        Map<Integer, SwarmBee> previous = new HashMap<>();
        for (SwarmBee bee : bees) {
            previous.put(bee.getData().getSlotId(), bee);
        }

        List<SwarmBee> next = new ArrayList<>(roster.size());
        Set<Integer> slotIds = new HashSet<>();
        for (int index = 0; index < roster.size(); index++) {
            SwarmBeeData data = roster.get(index);
            slotIds.add(data.getSlotId());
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
        flights.keySet().retainAll(slotIds);
    }

    /**
     * Ignores flights of bees not in the swarm, such as ones sent just before the bees were hidden.
     */
    private void setFlights(List<BeeFlight> received) {
        Set<Integer> slotIds = new HashSet<>();
        for (SwarmBee bee : bees) {
            slotIds.add(bee.getData().getSlotId());
        }

        for (BeeFlight flight : received) {
            if (slotIds.contains(flight.getSlotId())) {
                flights.put(flight.getSlotId(), flight);
            }
        }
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
        partialTicks = Enginex.getRenderPartialTicks();
        double ownerX = player.getPrevX() + (player.getX() - player.getPrevX()) * partialTicks;
        double ownerY = player.getPrevY() + (player.getY() - player.getPrevY()) * partialTicks;
        double ownerZ = player.getPrevZ() + (player.getZ() - player.getPrevZ()) * partialTicks;
        double ownerYaw = getBodyYaw(player, partialTicks);

        for (SwarmBee bee : bees) {
            SwarmBeeData data = bee.getData();
            BeeFlight flight = flights.get(data.getSlotId());
            if (flight != null && flight.isFinished(tick)) {
                flights.remove(data.getSlotId());
                flight = null;
            }

            ModelDisplay model = data.getModelDisplay();
            if (model == null) continue;

            if (flight == null) {
                BeeMotion.follow(data.getSeed(), bee.getIndex(), tick, position);
                position[0] += ownerX;
                position[1] += ownerY;
                position[2] += ownerZ;
            } else {
                BeeMotion.fly(flight, data.getSeed(), bee.getIndex(), tick, ownerX, ownerY, ownerZ, ownerYaw,
                        entityTracker, position);
            }

            double x = position[0];
            double y = position[1];
            double z = position[2];
            if (!bee.hasEntity()) {
                bee.attach(spawnEntity(currentWorld, model, x, y, z), x, y, z);
            }
            BeeWaypoint attack = flight == null ? null : flight.attackWaypoint(tick);
            if (flight == null) {
                bee.moveTowards(x, y, z, frameSeconds);
            } else {
                bee.fly(flight, x, y, z, frameSeconds, attack != null && locateTarget(attack) ? faceAt : null);
            }
            bee.animate(
                    flight != null && flight.isGathering(tick),
                    flight != null && flight.isConverting(tick),
                    attack != null
            );
        }

        entityPositions.keySet().retainAll(trackedThisFrame);
        trackedThisFrame.clear();
    }

    /**
     * Writes the x and z of the mob a bee attacks from the waypoint it stays at into
     * {@link #faceAt}: where the mob is drawn, or where it stood when the strike was planned.
     *
     * @return {@code false} if the waypoint does not tell where the mob is
     */
    private boolean locateTarget(BeeWaypoint waypoint) {
        double[] origin = waypoint.getOrigin();
        if (origin == null) return false;

        if (locateEntity(waypoint.getEntityId(), mobPosition)) {
            faceAt[0] = mobPosition[0];
            faceAt[1] = mobPosition[2];
        } else {
            faceAt[0] = origin[0];
            faceAt[1] = origin[2];
        }
        return true;
    }

    /**
     * Where an entity a flight's waypoints move with is drawn this frame, or was last drawn if it is
     * gone from the world.
     */
    private boolean locateEntity(int entityId, double[] out) {
        trackedThisFrame.add(entityId);
        double[] known = entityPositions.get(entityId);
        Entity entity = world == null ? null : world.getEntity(entityId);
        if (entity != null) {
            if (known == null) {
                known = new double[3];
                entityPositions.put(entityId, known);
            }
            known[0] = entity.getPrevX() + (entity.getX() - entity.getPrevX()) * partialTicks;
            known[1] = entity.getPrevY() + (entity.getY() - entity.getPrevY()) * partialTicks;
            known[2] = entity.getPrevZ() + (entity.getZ() - entity.getPrevZ()) * partialTicks;
        }
        if (known == null) return false;

        out[0] = known[0];
        out[1] = known[1];
        out[2] = known[2];
        return true;
    }

    /**
     * The way the player's body faces this frame, which is what the bag on their back turns with.
     * Interpolated the way the game draws it, across ±180° the short way round.
     */
    private static double getBodyYaw(EntityPlayerSP player, float partialTicks) {
        double previous = player.getPrevRenderYawOffset();
        double turn = ((player.getRenderYawOffset() - previous) % 360 + 540) % 360 - 180;
        return previous + turn * partialTicks;
    }

    private FakeEntityLivingBase spawnEntity(World world, ModelDisplay model, double x, double y, double z) {
        FakeEntityLivingBase entity = Enginex.getClientApi().entityProvider().newFakeArmorStand(world);
        entity.setEntityId(nextEntityId--);
        entity.setUniqueId(UUID.randomUUID());
        entity.setNoGravity(true);
        entity.setInvisible(true);
//        entity.setSmall(true);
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
