package dev.matswuuu.beeswarm.glossary.page;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.util.Palette2;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractGlossaryPage extends Container {

    public static final ButtonColor BROWN_TRANSPARENT = ButtonColor.createColor(
            "BROWN_TRANSPARENT",
            Palette2.BROWN,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT
    );

    String name;
    String mark;

    Container leftBlock;
    Container rightBlock;

    public AbstractGlossaryPage(String name, String mark) {
        this.name = name;
        this.mark = mark;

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

    @Setter
    @NonFinal
    boolean loaded;

    abstract public void load(JsonObject jsonObject);

    abstract public void select(String key);

}
