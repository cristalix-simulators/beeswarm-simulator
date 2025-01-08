package dev.matswuuu.beeswarm.mod.element.entity.enemy;

import dev.matswuuu.beeswarm.mod.data.entity.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mod.element.progressbar.NumericProgressBar;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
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
public class HealthBar extends NumericProgressBar {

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
            val maxHealth = (double) mob.getOriginalEntity().getMaxHealth();
            val health = mob.getOriginalEntity().getHealth();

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
        val renderEntity = mob.getRenderEntity();
        val lastX = renderEntity.getLastX();
        val lastY = renderEntity.getLastY();
        val lastZ = renderEntity.getLastZ();
        val box = renderEntity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();

        val partialTicks = Enginex.getRenderPartialTicks();
        val x = lastX + (renderEntity.getX() - lastX) * partialTicks;
        val y = lastY + (renderEntity.getY() - lastY) * partialTicks + entityHeight + 0.24 * mob.getScale();
        val z = lastZ + (renderEntity.getZ() - lastZ) * partialTicks;

        setPos(x, y, z);
    }
    
}
