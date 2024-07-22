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

    public HealthBar(Entity entity, int health, int maxHealth) {
        super(1, 0, Palette.RED);

        setChangeSpeed(1);
        setCarveSize(0.5);
        setOrigin(new V3(0.5, 0.5, 0.5));
        setSize(new V3(30, 3, 0));
        setColor(Palette.WORLD_GREY);
        getBar().getPos().setZ(-0.01);
        getText().setScale(new V3(0.15, 0.15, 0.15)).getPos().setZ(-0.015);

        registerEvent(PreTransformEvent.class, event -> {
            updateBarPos(entity);
            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            getRotation()
                    .setY(renderViewEntity.getPrevRotationYaw())
                    .setX(-renderViewEntity.getPrevRotationPitch());

            if (isThirdPerson)
                getRotation().add(0, 180, 0).multiply(new V3(-1, 1, 1));
        });
        registerEvent(PreTickEvent.class, event -> {
            setProgress((double) health / maxHealth);

            val formattedHealth = Utils.formatNumber(health) + "/" + Utils.formatNumber(maxHealth);

            getText().setValue(formattedHealth);
            getBar()
                    .setColor(Palette.RED.progressTo(
                            Palette.GREEN, getRenderProgress()).setAlpha(1.0));

            val barSize = Math.min(maxHealth / 20, 1);
            val size = getSize().setX(barSize * 30);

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
