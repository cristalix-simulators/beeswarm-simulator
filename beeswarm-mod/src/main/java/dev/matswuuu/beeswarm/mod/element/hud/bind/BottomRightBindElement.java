package dev.matswuuu.beeswarm.mod.element.hud.bind;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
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
//                .setPos(new V3(-8, 0))
                .setOrigin(Relative.RIGHT)
                .setAlign(Relative.LEFT);
        keyText.setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);
        val carved = new CarvedRectangle()
                .setCarveSize(2)
                .setColor(Palette.BLACK_62)
                .setSize(new V3(44, 26))
                .addChild(keyText);

        setOrigin(Relative.CENTER);
        setSpacing(8);
        addChild(descriptionText, carved);
    }

    @Override
    public void setKey(int key) {
        val keyName = Enginex.getClientApi().settingsManager().getKeyDisplayString(key);
        keyText.setValue(String.format("[%s]", keyName));
    }

}
