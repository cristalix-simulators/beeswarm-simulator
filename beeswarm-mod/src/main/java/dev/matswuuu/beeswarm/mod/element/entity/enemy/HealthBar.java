package dev.matswuuu.beeswarm.mod.element.entity.enemy;

import dev.matswuuu.beeswarm.mod.element.progressbar.NumericProgressBar;
import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HealthBar extends NumericProgressBar {

    Entity entity;

    public HealthBar(EntityLivingBase entity) {
        super(1, 0, Palette.RED);
        this.entity = entity;

        setChangeSpeed(1);
        setCarveSize(0.5);
        setOrigin(0.5, 0.5, 0.5);
        setSize(30, 3, 0);
        setColor(Palette.WORLD_GREY);
        getBar().setPosZ(-0.01);
        getTextElement().setScale(0.16).setPosZ(-0.016);

        registerEvent(PreTransformEvent.class, event -> {
            updateBarPos();

            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().isPlayerInThirdPersonView())
                rotation.add(0, 180, 0).multiply(-1, 1, 1);

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, event -> {
            val maxHealth = (double) entity.getMaxHealth();
            val health = entity.getHealth();

            setProgress((double) health / maxHealth);
            bar.setColor(Palette.RED.progressTo(Palette.GREEN, getRenderProgress()).setAlpha(1));
            textElement.setValue(String.format("num(%s)/num(%s)", health, maxHealth));

            val barSize = maxHealth > 1_000_000 ?
                    Math.min(maxHealth / 50D, 1.35) : Math.min(maxHealth / 20D, 1);
            setSizeX(barSize * 30);
            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updateBarPos();
        });
    }

    private void updateBarPos() {
        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();

        val partialTicks = Enginex.getRenderPartialTicks();
        val x = lastX + (entity.getX() - lastX) * partialTicks;
        val y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + 1;
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        setPos(x, y, z);
    }
    
}
