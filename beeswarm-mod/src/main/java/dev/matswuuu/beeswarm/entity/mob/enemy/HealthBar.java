package dev.matswuuu.beeswarm.entity.mob.enemy;

import dev.matswuuu.beeswarm.utils.Utils;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.event.render.RenderTickPost;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class HealthBar extends ProgressBar {

    private static boolean isThirdPerson;

    static {
        Enginex.registerEvent(RenderTickPost.class, event ->
                isThirdPerson = (int) Enginex.getClientApi().settingsManager().getOptionValue("thirdPersonView") == 2);
    }

    public HealthBar(EnemyMob<?> mob) {
        super(1, 0, Palette.RED);

        val entity = mob.getEntity();
        val maxHealth = mob.getMaxHealth();

        setChangeSpeed(1);
        setCarveSize(0.5);
        setOrigin(new V3(0.5, 0.5, 0.5));
        setSize(new V3(30, 3, 0));
        setColor(Palette.WORLD_GREY);
        getBar().setPosZ(-0.01);
        getText().setScale(new V3(0.15, 0.15, 0.15)).setPosZ(-0.015);

        registerEvent(PreTransformEvent.class, event -> {
            updateBarPos(entity);
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            setRotationY(renderViewEntity.getPrevRotationYaw());
            setRotationX(-renderViewEntity.getPrevRotationPitch());

            if (isThirdPerson) {
                addRotation(0, 180, 0);
                multiplyRotation(-1, 1, 1);
            }
        });
        registerEvent(PreTickEvent.class, event -> {
            val health = mob.getHealth();
            setProgress((double) health / maxHealth);

            val formattedHealth = Utils.formatNumber(health) + "/" + Utils.formatNumber(maxHealth);

            getText().setValue(formattedHealth);
            getBar().setColor(Palette.RED.progressTo(
                            Palette.GREEN, getRenderProgress()).setAlpha(1.0));

            val barSize = Math.min(maxHealth / 20, 1);
            setSizeX(barSize * 30);
            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos(entity);
        });

    }

    private void updateBarPos(Entity entity) {
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();
        val partialTicks = Enginex.getRenderPartialTicks();

        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();

        val x = lastX + (entity.getX() - lastX) * partialTicks;
        val y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + 0.75;
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        setPos(x, y, z);
    }
    
}
