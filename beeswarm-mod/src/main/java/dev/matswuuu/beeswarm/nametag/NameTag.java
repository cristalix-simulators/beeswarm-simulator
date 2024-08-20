package dev.matswuuu.beeswarm.nametag;

import dev.xdark.clientapi.entity.Entity;
import dev.xdark.clientapi.entity.EntityPlayer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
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
        val text = new Text().setOriginAndAlign(Relative.CENTER);
        registerEvent(PreTransformEvent.class, event -> {
            updateBarPos(entity);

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
            text.setValue(entity.getCustomNameTag());
            var textSize = text.getSize();
            setSize(new V3(textSize.getX() + 28, textSize.getY()))
                    .setEnabled(!entity.getCustomNameTag().isEmpty());
        });

        setColor(Palette.WORLD_GREY.alpha(0.62));
        addChild(text);
        setWorldRenderDistance(entity instanceof EntityPlayer ? 16 : 64);
    }

    private void updateBarPos(Entity entity) {
        val lastX = entity.getLastX();
        val lastY = entity.getLastY();
        val lastZ = entity.getLastZ();
        val partialTicks = Enginex.getRenderPartialTicks();
        val box = entity.getEntityBoundingBox();
        val entityHeight = box.getMaxY() - box.getMinY();

        val x = lastX + (entity.getX() - lastX) * partialTicks;
        val y = lastY + (entity.getY() - lastY) * partialTicks + entityHeight + 1.1;
        val z = lastZ + (entity.getZ() - lastZ) * partialTicks;

        setPos(x, y, z);
    }

}
