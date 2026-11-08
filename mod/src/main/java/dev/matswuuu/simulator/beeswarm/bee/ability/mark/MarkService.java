package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.Bean;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.world.World;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.boundingbox.AxisAlignedBB;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Draws the player's marks ({@link MarkAddPayload}) until their lifetime runs out. Every mark turns
 * green while the player stands in any of them and is white otherwise. Marks of a world the player
 * left are dropped.
 */
public class MarkService implements Bean {

    /**
     * Below the swarm's bees, which count down from -2 000 000.
     */
    private static final int FIRST_ENTITY_ID = -3_000_000;
    private static final int ANGLES = 8;

    private final List<MarkZone> marks = new ArrayList<>();
    private final Random random = new Random();
    private World world;
    private int nextEntityId = FIRST_ENTITY_ID;

    @Override
    public void init() {
        MessageService.registerListener(MarkAddPayload.class, MarkAddPayload.CHANNEL, this::addMark);
        Enginex.registerEvent(GameLoop.class, event -> update());
    }

    @Override
    public void destroy() {
        clear(true);
    }

    private void update() {
        if (marks.isEmpty()) return;

        EntityPlayerSP player = Enginex.getPlayer();
        if (player == null) return;

        if (player.getWorld() != world) {
            clear(false);
            return;
        }

        long now = System.currentTimeMillis();
        Iterator<MarkZone> iterator = marks.iterator();
        while (iterator.hasNext()) {
            MarkZone mark = iterator.next();
            if (now >= mark.getRemoveTime()) {
                remove(mark, true);
                iterator.remove();
            }
        }

        AxisAlignedBB playerBox = new AxisAlignedBB(player.getEntityBoundingBox());
        boolean inside = false;
        for (MarkZone mark : marks) {
            if (mark.getArea().intersectsWith(playerBox)) {
                inside = true;
                break;
            }
        }

        Color color = inside ? Palette.GREEN : Palette.WHITE;
        for (MarkZone mark : marks) {
            mark.setColor(color);
        }
    }

    private void addMark(MarkAddPayload payload) {
        World currentWorld = Enginex.getWorld();
        if (currentWorld == null) return;
        if (currentWorld != world) {
            clear(false);
            world = currentWorld;
        }

        double[] pos = payload.getPos();
        V3 position = new V3(pos[0], pos[1], pos[2]);
        FakeEntityArmorStand entity = payload.getModelDisplay() == null
                ? null
                : spawnEntity(currentWorld, payload.getModelDisplay(), position);

        MarkZone mark = new MarkZone(entity, System.currentTimeMillis() + payload.getLifetime(),
                position, payload.getSize(), payload.getHeight(), ANGLES);
        WorldContext.add(mark);
        marks.add(mark);
    }

    private FakeEntityArmorStand spawnEntity(World world, ModelDisplay model, V3 pos) {
        FakeEntityArmorStand entity = Enginex.getClientApi().entityProvider().newFakeArmorStand(world);
        entity.setEntityId(nextEntityId--);
        entity.setUniqueId(UUID.randomUUID());
        entity.setNoGravity(true);
        entity.setInvisible(true);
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

        // The model turns with the stand's body, so every yaw is set, as for the swarm's bees.
        float yaw = random.nextFloat() * 360 - 180;
        entity.setYaw(yaw);
        entity.setPrevRenderYawOffset(yaw);
        entity.setRenderYawOffset(yaw);
        entity.setPrevRotationYawHead(yaw);
        entity.setRotationYawHead(yaw);
        entity.teleport(pos.getX(), pos.getY(), pos.getZ());
        entity.spawn();
        return entity;
    }

    /**
     * @param removeEntities whether to remove the armor stands, which is skipped when they went
     *                       away with the world the player left
     */
    private void clear(boolean removeEntities) {
        for (MarkZone mark : marks) {
            remove(mark, removeEntities);
        }
        marks.clear();
        world = null;
    }

    private void remove(MarkZone mark, boolean removeEntity) {
        mark.markRemoved();
        WorldContext.remove(mark);
        if (removeEntity && mark.getEntity() != null) {
            mark.getEntity().remove();
        }
    }

}
