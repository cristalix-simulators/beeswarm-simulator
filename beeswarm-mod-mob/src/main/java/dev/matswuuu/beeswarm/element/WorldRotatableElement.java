package dev.matswuuu.beeswarm.element;

import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.V3;
import lombok.val;

public abstract class WorldRotatableElement extends VerticalLayout {

    public WorldRotatableElement() {
        setInset(14);
        setSpacing(14);
        setScale(0.16);
        setOrigin(0.5, 0.5, 0.5);

        registerEvents();
    }

    protected void registerEvents() {
        registerEvent(PreTransformEvent.class, event -> {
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
    }

}
