package dev.matswuuu.beeswarm.hud.bind.element;

import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

public class HotBarBindElement extends OverlayBindElement {

    public HotBarBindElement(int index, KeyBinding keyBinding, String imagePath) {
        super(index, keyBinding);

        keyText.setPos(new V3(4, 4))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val image = new Image()
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(keyText);
        ImageUtil.setTexture(image, imagePath);

        setInset(10);
        setCarveSize(2);
        setSize(new V3(52, 52));
        setColor(Palette.BLACK_62);
        setTooltip(description, true);
        addChild(image);
    }

    @Override
    public void setKey(int key) {
        val keyName = Enginex.getClientApi().settingsManager().getKeyDisplayString(key);
        keyText.setValue(keyName);
    }

}
