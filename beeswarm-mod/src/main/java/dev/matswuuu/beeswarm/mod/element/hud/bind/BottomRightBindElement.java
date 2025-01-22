package dev.matswuuu.beeswarm.mod.element.hud.bind;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BottomRightBindElement extends OverlayBindElement {

    Text descriptionText;

    public BottomRightBindElement(int index, int key, String description) {
        super(index, key, description);
        descriptionText = new Text(description)
                .setId("description")
                .setShadow(true)
                .setPos(new V3(-8, 0))
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT);

        keyText.setPos(new V3(1, 0))
                .setColor(Palette.YELLOW)
                .setOriginAndAlign(Relative.CENTER);

        setColor(Palette.BLACK.alpha(0.62));
        setOutlineColor(Palette.GREY.alpha(0.28));
        setSize(new V3(44, 26));
        addChild(descriptionText);
    }

    @Override
    public void setKey(int key) {
        val keyName = Enginex.getClientApi().settingsManager().getKeyDisplayString(key);
        keyText.setValue(String.format("[%s]", keyName));
    }

}
