package dev.matswuuu.beeswarm.input.bind.overlay;

import lombok.val;
import dev.matswuuu.sprukkit.input.bind.AbstractBind;
import dev.matswuuu.sprukkit.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.function.Consumer;

public class HudElement extends AbstractBind {

    public HudElement(int key, Consumer<AbstractElement<?>> consumer,
                      String description, String keyName) {
        super(key, consumer);

        val descriptionElement = new Text(description)
                .setId("description")
                .setPos(new V3(-170, 0))
                .setOriginAndAlign(Relative.LEFT);

        val keyElement = new Text("[" + keyName + "]")
                .setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        setOutlineColor(Palette.GREY_DARK);
        setColor(Palette.BLACK.alpha(0.62));
        setSize(new V3(38, 26));
        addChild(descriptionElement, keyElement);
    }

}
