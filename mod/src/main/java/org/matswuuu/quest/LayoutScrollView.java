package org.matswuuu.quest;

import ru.cristalix.enginex.element.AbstractScrollView;

import java.util.function.BiConsumer;

public class LayoutScrollView extends AbstractScrollView {

    @Override
    protected BiConsumer getLayoutPostRender() {
        return null;
    }

    @Override
    protected void setupHandleBar() {

    }

    @Override
    protected double getLayoutMaxOffset() {
        return 0;
    }

    @Override
    protected double getCurrentHandleOffset() {
        return 0;
    }

    @Override
    protected void changeLayoutSize() {

    }

    @Override
    protected double getMaxHandlePos() {
        return 0;
    }

    @Override
    protected void calculateScrollProgress(double maxHandlePos, double mouseX, double mouseY) {

    }

    @Override
    protected void setHandlePosInternal(double pos) {

    }

    @Override
    protected void setLayoutPos(double pos) {

    }

}
