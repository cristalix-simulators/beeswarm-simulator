package dev.matswuuu.beeswarm.mod.screen.glossary.page;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractGlossaryPage extends Container {

    public static final ButtonColor BROWN_TRANSPARENT = ButtonColor.createColor(
            "BROWN_TRANSPARENT",
            Palette2.BROWN,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT
    );

    Container leftBlock;
    Container rightBlock;

    public AbstractGlossaryPage() {
        val size = new V3(402, 388 + 14 + 48);
        leftBlock = new Container()
                .setSize(size)
                .setPos(new V3(0, 30))
                .setOriginAndAlign(new V3(0.124, 0));
        rightBlock = new Container()
                .setSize(size)
                .setPos(new V3(0, 30))
                .setOrigin(new V3(0.06, 0))
                .setAlign(new V3(0.56, 0));

        setSize(new V3(1058, 560));
        addChild(leftBlock, rightBlock);
    }

    abstract public void load(AdvancedByteBuf data);

}
