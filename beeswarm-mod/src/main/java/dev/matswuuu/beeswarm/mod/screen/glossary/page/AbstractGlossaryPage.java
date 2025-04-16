package dev.matswuuu.beeswarm.mod.screen.glossary.page;

import dev.matswuuu.beeswarm.mod.screen.glossary.GlossaryScreen;
import dev.matswuuu.beeswarm.mod.utils.Palette2;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.math.V3;

import java.util.concurrent.Callable;
import java.util.function.Supplier;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractGlossaryPage<T> extends Container {

    public static final ButtonColor BROWN_TRANSPARENT = ButtonColor.createColor(
            "BROWN_TRANSPARENT",
            Palette2.BROWN,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT,
            Palette2.BROWN_ULTRA_LIGHT
    );

    Supplier<T> loadSupplier;
    @Getter
    String mark;

    Container leftBlock;
    Container rightBlock;

    @NonFinal
    boolean loaded;
    @Setter
    @NonFinal
    GlossaryScreen screen;

    public AbstractGlossaryPage(Supplier<T> loadSupplier, String mark) {
        this.loadSupplier = loadSupplier;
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

    abstract protected void load(T data);

    public void load() {
        if (!loaded) load(loadSupplier.get());
        loaded = true;
    }

    public void open() {
        load();
        screen.move(this);
        screen.open();
    }

}
