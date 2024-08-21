package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.element.HealthBar;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventMobManager implements Manager {

    Map<UUID, HealthBar> healthBars = new HashMap<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add-health-bar", this::addHealthBar);
        modTransferManager.registerChannel("bss:remove-health-bar", UUID.class, this::removeHealthBar);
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

}
