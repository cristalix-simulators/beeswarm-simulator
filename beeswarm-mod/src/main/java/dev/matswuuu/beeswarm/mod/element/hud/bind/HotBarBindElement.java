package dev.matswuuu.beeswarm.mod.element.hud.bind;

import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class HotBarBindElement extends OverlayBindElement {

    public HotBarBindElement(int index, int key,
                             String description, String imagePath) {
        super(index, key, description);

        val image = new Image(imagePath)
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.CENTER);

        keyText.setSize(new V3(16, 16))
                .setPos(new V3(-4, -4))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        setSize(new V3(52, 52));
        setColor(Palette.BLACK.alpha(0.62));
        setOutlineColor(Palette.GREY.alpha(0.28));
        setTooltip(description);
        addChild(image);
    }

    @Override
    public void setKey(int key) {
        val keyName = Enginex.getClientApi().settingsManager().getKeyDisplayString(key);
        keyText.setValue(keyName);
    }

}
