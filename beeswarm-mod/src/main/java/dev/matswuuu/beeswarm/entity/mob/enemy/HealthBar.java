package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.utils.Utils;
import dev.xdark.clientapi.entity.Entity;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HealthBar extends ProgressBar {

    EnemyMob mob;

    public HealthBar(EnemyMob mob) {
        super(1, 0, Palette.RED);
        this.mob = mob;

        setChangeSpeed(1);
        setCarveSize(0.5);
        setOrigin(0.5, 0.5, 0.5);
        setSize(30, 3, 0);
        setColor(Palette.WORLD_GREY);
        getBar().setPosZ(-0.01);
        getText().setScale(0.16).setPosZ(-0.016);

        registerEvent(PreTransformEvent.class, event -> {
            updateBarPos(mob.getRenderEntity());

            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().getThirdPersonView() == 2)
                rotation.add(0, 180, 0).multiply(-1, 1, 1);

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, event -> {
            val maxHealth = (double) mob.getMaxHealth();
            val health = mob.getHealth();

            setProgress((double) health / maxHealth);
            val formattedHealth = Utils.formatNumber(health) + "/" + Utils.formatNumber(maxHealth);

            getText().setValue(formattedHealth);
            getBar().setColor(Palette.RED.progressTo(
                            Palette.GREEN, getRenderProgress()).setAlpha(1));

            val barSize = Math.min(maxHealth / 20D, 1);
            val size = getSize().setX(barSize * 30);
            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos(mob.getRenderEntity());
        });

    }

    private void updateBarPos(Entity entity) {
        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();
        val partialTicks = Enginex.getRenderPartialTicks();
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();

        val x = lastX + (entity.getX() - lastX) * partialTicks;
        val y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + 1.1 * mob.getScale();
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        setPos(x, y, z);
    }
    
}
