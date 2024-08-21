package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.element.HealthBar;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobManager implements Manager {

    Map<UUID, HealthBar> healthBars = new HashMap<>();
    BeeManager beeManager;

    @NonFinal
    List<Entity> targetMobs;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add-health-bar", this::addHealthBar);
        modTransferManager.registerChannel("bss:remove-health-bar", UUID.class, this::removeHealthBar);
        modTransferManager.registerChannel("bss:add-target-mob", int.class, this::addTarget);
        modTransferManager.registerChannel("bss:remove-target-mob", int.class, this::removeTarget);
    }

    @Override
    public void initialize() {
        targetMobs = beeManager.getTargetMobs();
    }

    private void addHealthBar(AdvancedByteBuf data) {
        val entity = (EntityLivingBase) Enginex.getWorld().getEntity(data.readInt());
        val scale = data.readDouble();
        val healthBar = new HealthBar(scale, entity, entity);

        WorldContext.add(healthBar);
        healthBars.put(entity.getUniqueID(), healthBar);
    }

    private void removeHealthBar(UUID uuid) {
        val healthBar = healthBars.remove(uuid);
        WorldContext.remove(healthBar);
    }

    private void addTarget(int entityId) {
        targetMobs.add(Enginex.getWorld().getEntity(entityId));
    }

    private void removeTarget(int entityId) {
        targetMobs.remove(Enginex.getWorld().getEntity(entityId));
    }

}
