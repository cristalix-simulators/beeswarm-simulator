package dev.matswuuu.beeswarm.mod.element;


import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractGuiScreen;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.GuiScreen;

public abstract class CarvedRectangleBuilder extends CarvedRectangle {

    public static abstract class CarvedRectangleBuilderBuilder<C extends CarvedRectangleBuilder, B extends CarvedRectangleBuilderBuilder<C, B>> {

        protected abstract B self();

        public abstract C build();

    }

    protected CarvedRectangleBuilder(CarvedRectangleBuilderBuilder<?, ?> builder) {
    }

    protected CarvedRectangleBuilder() {

    }

}