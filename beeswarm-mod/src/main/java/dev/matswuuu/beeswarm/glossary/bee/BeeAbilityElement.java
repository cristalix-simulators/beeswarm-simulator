package dev.matswuuu.beeswarm.glossary.bee;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeAbilityElement extends CarvedRectangle {

    String name;
    String localizedName;
    String description;

    public BeeAbilityElement(String name, String localizedName, String description) {
        this.name = name;
        this.localizedName = localizedName;
        this.description = description;

        val nameElement = new Text(localizedName)
                .setAutoSkip(150)
                .setScale(new V3(1.4, 1.4))
                .setPos(new V3(20, 35))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val descriptionElement = new Text(description)
                .setLineHeight(22)
                .setAutoSkip(400)
                .setPos(new V3(20, 25))
                .setOriginAndAlign(Relative.LEFT);

        val image = new Image(name)
                .setSize(new V3(60, 60))
                .setPos(new V3(-20, 20))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        setOutline(4);
        setColor(Palette.GREY_DARK.alpha(0.62));
        setSize(new V3(440, 250));
        setOriginAndAlign(Relative.CENTER);
        addChild(nameElement, descriptionElement, image);
    }
}
