package dev.matswuuu.beeswarm.mod.glossary.page;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.glossary.GlossaryScreen;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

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

    Map<String, Boolean> loadedMap = new HashMap<>();
    @Setter
    @NonFinal
    boolean preloaded;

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

    abstract public void preload(ByteBufReadContext context, AdvancedByteBuf data);

    abstract public void load(ByteBufReadContext context, String key, AdvancedByteBuf data);

    abstract public void select(String key);

    protected void addElement(String key) {
        loadedMap.put(key, false);
    }

    public void trySelect(String key) {
        if (loadedMap.getOrDefault(key, false)) {
            select(key);
        } else {
            ModTransferManager.get().send(MessageChannel.GLOSSARY_LOAD_REQUEST, name, key);
        }
    }

}
