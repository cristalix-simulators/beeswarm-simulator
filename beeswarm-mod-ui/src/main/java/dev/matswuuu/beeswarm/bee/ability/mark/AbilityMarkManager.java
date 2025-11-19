package dev.matswuuu.beeswarm.bee.ability.mark;

import dev.matswuuu.beeswarm.payload.bee.ability.mark.MarkAddPayload;
import dev.matswuuu.beeswarm.util.RandomUtils;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.boundingbox.AxisAlignedBB;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityMarkManager implements Manager {

    List<MarkZone> marks = new ArrayList<>();
    MarkLinkRenderer markLinkRenderer = new MarkLinkRenderer(marks);

    @Override
    public void initialize() {
        Enginex.registerEvent(GameLoop.class, event -> {
            val current = TimeUtil.millis();
            marks.removeIf(mark -> {
                if (current >= mark.getRemoveTime()) {
                    removeMark(mark);
                    return true;
                } else {
                    return false;
                }
            });

            val playerBB = new AxisAlignedBB(Enginex.getPlayer().getEntityBoundingBox());
            val intersects = marks.stream()
                    .anyMatch(mark -> mark.updateAndGetBoundingBox().intersectsWith(playerBB));
            val color = intersects ? Palette.GREEN : Palette.WHITE;
            markLinkRenderer.setColor(color);
            for (val mark : marks) {
                mark.setColor(color);
            }
        });
    }

    @Override
    public void disable() {
        val world = Enginex.getWorld();
        for (val mark : marks) {
            world.removeEntity(mark.getEntity());
        }
    }

    private Entity spawnEntity(MarkAddPayload payload) {
        val world = Enginex.getWorld();
        val entity = (EntityArmorStand) Enginex.getClientApi().entityProvider()
                .newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setEntityId(-RandomUtils.nextInt(55_555, 99_999));
        entity.setNoGravity(true);
        entity.setInvisible(true);
        entity.scale(2, 2, 2);
        entity.setSize(1, 3);

        val itemStack = ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", payload.getModelPath())
                .get();
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, itemStack);

        val yaw = RandomUtils.nextFloat(0, 360) - 180;
        val location = payload.getLocation();
        entity.teleport(location.getX(), location.getY() - 2, location.getZ());
        entity.setYaw(yaw);
        world.spawnEntity(entity);

        return entity;
    }

    public void addMark(MarkAddPayload payload) {
        val entity = spawnEntity(payload);
        val size = payload.getSize();
        val location = payload.getLocation();

        val lifetime = payload.getLifetime();
        val mark = new MarkZone(entity, TimeUtil.millis() + lifetime)
                .setAngles(8)
                .setColor(Palette.WHITE)
                .setSize(new V3(size, 3, size))
                .setPos(new V3(location.getX(), location.getY(), location.getZ()));
        WorldContext.add(mark);
        marks.add(mark);
    }

    private void removeMark(MarkZone mark) {
        WorldContext.remove(mark);
        Enginex.getWorld().removeEntity(mark.getEntity());
    }

}
