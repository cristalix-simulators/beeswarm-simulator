package dev.matswuuu.beeswarm.mod.nametag;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityPlayer;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.event.tick.PreTransformEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.MutableV3;
import ru.cristalix.enginex.util.math.V3;

public class NameTag extends CarvedRectangle {

    public NameTag(Entity entity) {
        val text = new Text().setOriginAndAlign(Relative.CENTER).setPosZ(-0.016);

        updatePos(entity);
        registerEvent(PreTransformEvent.class, event -> {
            updatePos(entity);

            val renderViewEntity = Enginex.getMinecraft().getRenderViewEntity();
            val rotation = new MutableV3(
                    -renderViewEntity.getPrevRotationPitch(),
                    renderViewEntity.getPrevRotationYaw()
            );

            if (Enginex.getGameSettings().getThirdPersonView() == 2)
                rotation.add(0, 180, 0).multiply(-1, 1, 1);

            setRotation(new V3(rotation));
        });
        registerEvent(PreTickEvent.class, e -> {
            var name = entity.getCustomNameTag();
            if (name.isEmpty()) name = entity.getDisplayNameForRendering();
            text.setValue(name);

            var textSize = text.getSize();
            setSize(new V3(textSize.getX() + 20, textSize.getY() + 20));
            setRenderSize(new V3(size.getX(), size.getY(), size.getX()));
            setEnabled(!name.isEmpty());
        });

        setOutline(0);
        setScale(0.16);
        setColor(Palette.BLACK.alpha(0.62));
        addChild(text);
        setOrigin(0.5, 0.5, 0.5);
        setWorldRenderDistance(entity instanceof EntityPlayer ? 24 : 48);
    }

    private void updatePos(Entity entity) {
        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();
        val partialTicks = Enginex.getRenderPartialTicks();
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();

        val x = lastX + (entity.getX() - lastX) * partialTicks;
        var y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + (size.getY() - 36) / 100 + 0.45;
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        if (entity instanceof EntityArmorStand) y += 0.1;

        setPos(x, y, z);
    }

}
