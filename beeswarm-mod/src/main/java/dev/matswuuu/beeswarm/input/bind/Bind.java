package dev.matswuuu.beeswarm.input.bind;

import lombok.val;
import dev.matswuuu.sprukkit.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.function.Consumer;

public class Bind extends AbstractBind {

    public Bind(String keyName, Consumer<AbstractElement<?>> consumer,
                int key, String imagePath) {
        super(key, consumer);

        setSize(new V3(45, 45));
        setColor(Palette.BLACK.alpha(0.62));

        val image = new Image(imagePath)
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.CENTER);

        val text = new Text(keyName)
                .setSize(new V3(15, 15))
                .setPos(new V3(-5, -5))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        addChild(image, text);
    }

}
