package dev.matswuuu.beeswarm.hud.bind.overlay.bottomright;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class BottomRightBindElement extends OverlayBindElement {

    public BottomRightBindElement(int index, int key, String description) {
        super(index, key, description);
        val descriptionText = new Text(description)
                .setId("description")
                .setPos(new V3(-8, 0))
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT);

        keyText.setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        setOutlineColor(Palette.GREY_DARK);
        setColor(Palette.BLACK.alpha(0.62));
        setSize(new V3(44, 26));
        addChild(descriptionText);
    }

    @Override
    public void setKey(int key) {
        keyText.setValue("[" + Keyboard.getKeyName(key) + "]");
    }

}
