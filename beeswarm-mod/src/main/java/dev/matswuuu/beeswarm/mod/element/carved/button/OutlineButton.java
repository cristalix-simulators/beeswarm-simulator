package dev.matswuuu.beeswarm.mod.element.carved.button;

import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;

public class OutlineButton extends Button {

    public OutlineButton(ButtonColor color) {
        super(color);
    }

    public OutlineButton setColor(Color color) {
        super.setColor(Palette.WHITE_0);
        setOutlineColor(color);
        return this;
    }

    @Override
    public void smoothChangeColor(Color changeColor, double seconds) {
        Animation.stop(this, "change_color");
        Color startColor = getOutlineColor();
        if (startColor == null) return;

        if (startColor.getDecimal() == changeColor.getDecimal()) return;

        Animation.play(genericThis, "change_color", seconds, (element, progress) -> {
            this.outlineColor = startColor.progressTo(changeColor, progress);
            markDirty();
        }).onComplete(element -> {
            this.outlineColor = changeColor;
            markDirty();
        });
    }

}
