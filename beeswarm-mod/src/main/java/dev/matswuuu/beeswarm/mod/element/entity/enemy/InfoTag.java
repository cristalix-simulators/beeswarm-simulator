package dev.matswuuu.beeswarm.mod.element.entity.enemy;

import dev.matswuuu.beeswarm.NBTKey;
import dev.matswuuu.beeswarm.mod.data.entity.ClientEntity;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.xdark.clientapi.entity.EntityLivingBase;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InfoTag extends VerticalLayout {

    ProgressBar healthBar = new ProgressBar(1, 0, Palette.RED);
    Text textElement = new Text();

    ClientEntity clientEntity;

    public InfoTag(ClientEntity clientEntity) {
        this.clientEntity = clientEntity;

        healthBar.setChangeSpeed(1)
                .setCarveSize(0.5)
                .setScale(6)
                .setSize(new V3(30, 3))
                .setColor(Palette.WORLD_GREY)
                .setOriginAndAlign(Relative.CENTER);
        healthBar.getBar()
                .setPosZ(-0.01);
        val barTextElement = healthBar.getTextElement();
        barTextElement.setScale(0.16)
                .setPosZ(-0.016)
                .addFormatter(NumberTextFormatter.numberFormatter(barTextElement));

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
            healthBar.getTextElement().setValue(String.format("num(%s)/num(%s)", health, maxHealth));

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
