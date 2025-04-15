package dev.matswuuu.beeswarm.mod.element.hud.bind;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class HotBarBindElement extends OverlayBindElement {

    public HotBarBindElement(int index, int key,
                             String description, String imagePath) {
        super(index, key, description);

        keyText.setPos(new V3(4, 4))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val image = new Image(imagePath)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(keyText);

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
