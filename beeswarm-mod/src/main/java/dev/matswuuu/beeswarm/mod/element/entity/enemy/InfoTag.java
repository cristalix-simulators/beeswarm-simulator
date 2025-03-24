package dev.matswuuu.beeswarm.mod.element.entity.enemy;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.element.progressbar.NumericProgressBar;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InfoTag extends VerticalLayout {

    ProgressBar healthBar = new ProgressBar(1, 0, Palette.RED);
    Text textElement = new Text();

    ClientEntity clientEntity;

    public InfoTag(ClientEntity clientEntity) {
        this.clientEntity = clientEntity;

        healthBar.setChangeSpeed(1)
                .setScale(1 / 0.16)
                .setCarveSize(0.5)
                .setSize(new V3(30, 3))
                .setColor(Palette.WORLD_GREY)
                .setOriginAndAlign(Relative.CENTER);
        healthBar.getBar()
                .setPosZ(-0.01);
        healthBar.getTextElement()
                .setScale(0.16)
                .setPosZ(-0.016);

        textElement.setPosZ(-0.016)
                .setOriginAndAlign(Relative.CENTER);

        val textLayout = new VerticalLayout()
                .setInset(8)
                .setOutline(0)
                .setColor(Palette.BLACK.alpha(0.25))
                .addChild(textElement);

        setInset(14);
        setSpacing(14);
        setScale(0.16);
        setSize(new V3(20, 20));
        setOrigin(0.5, 0.5, 0.5);
        addChild(healthBar, textLayout);

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreTransformEvent.class, event -> {
            updatePos();

            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().isPlayerInThirdPersonView()) {
                rotation.add(0, 180, 0).multiply(-1, 1, 1);
            }

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, event -> {
            val entity = (EntityLivingBase) clientEntity.getEntity();
            val maxHealth = (double) entity.getMaxHealth();
            val health = entity.getHealth();
            healthBar.setProgress((double) health / maxHealth);

            val color = Palette.RED.progressTo(Palette.GREEN, healthBar.getRenderProgress());
            healthBar.getBar().setColor(color.setAlpha(1));
//            healthBar.getTextElement().setValue(String.format("num(%s)/num(%s)", health, maxHealth));
            healthBar.getTextElement().setValue(String.format("%s/%s", NumberFormatter.formatNumber(health), NumberFormatter.formatNumber(maxHealth)));

            val barSize = maxHealth > 1_000_000 ?
                    Math.min(maxHealth / 50D, 1.35) : Math.min(maxHealth / 20D, 1);
            healthBar.setSizeX(barSize * 30);

            var name = entity.getCustomNbt().getString(NBTKey.NAME);
            if (name == null || name.isEmpty()) name = entity.getDisplayNameForRendering();
            textElement.setValue(name);

            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            updatePos();
        });
    }

    private double interpolate(double current, double last) {
        return (current - last) * Enginex.getRenderPartialTicks() + last;
    }

    private void updatePos() {
        val entity = clientEntity.getEntity();
        val boundingBox = clientEntity.getBoundingBox();
        val entityHeight = boundingBox.getMaxY() - boundingBox.getMinY();
        val x = interpolate(entity.getX(), entity.getLastX());
        val y = interpolate(entity.getY(), entity.getLastY()) + entityHeight;
        val z = interpolate(entity.getZ(), entity.getLastZ());
        setPos(x, y, z);
    }

}
