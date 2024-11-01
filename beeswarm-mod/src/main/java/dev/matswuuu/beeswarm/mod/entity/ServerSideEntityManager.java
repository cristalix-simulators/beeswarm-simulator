package dev.matswuuu.beeswarm.mod.entity;

import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.render.RenderTickPost;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ServerSideEntityManager implements Manager {

    @AutowiredBean
    EntityManager entityManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(RenderTickPost.class, event -> {
            for (val mob : entityManager.getEntityMap().values()) {
                if (!(mob instanceof ServerSideEntity)) continue;

                val enemyMob = (ServerSideEntity) mob;
                val originalEntity = enemyMob.getOriginalEntity();
                val lastX = originalEntity.getLastX();
                val lastY = originalEntity.getLastY();
                val lastZ = originalEntity.getLastZ();

                val scale = enemyMob.getScale();
                val partialTicks = Enginex.getRenderPartialTicks();
                val x = lastX + (originalEntity.getX() - lastX) * partialTicks;
                val y = lastY + (originalEntity.getY() - lastY) * partialTicks -
                        (scale == 1 ? 0.5 : scale * 0.7);
                val z = lastZ + (originalEntity.getZ() - lastZ) * partialTicks;

                val renderEntity = enemyMob.getRenderEntity();
                renderEntity.teleport(x, y, z);
                renderEntity.setYaw(originalEntity.getRotationYaw());
                renderEntity.setPitch(originalEntity.getRotationPitch());
            }
        });
    }

}
