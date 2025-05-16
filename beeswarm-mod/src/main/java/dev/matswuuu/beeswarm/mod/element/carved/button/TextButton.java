package dev.matswuuu.beeswarm.mod.element.carved.button;

import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;

public class TextButton extends Button {

    public TextButton(String text, ButtonColor color) {
        super(text, color);
        textElement.setInteractive(false);
        setSize(textElement.getSize());
    }

    public TextButton(String text) {
        this(text, ButtonColor.GREY_86);
    }

    public TextButton setColor(Color color) {
        super.setColor(Palette.WHITE_0);
        if (textElement != null) textElement.setColor(color);
        return this;
    }

    @Override
    public void smoothChangeColor(Color changeColor, double seconds) {
        Animation.stop(this, "change_color");
        if (textElement == null) return;

        Color startColor = textElement.getColor();
        if (startColor.getDecimal() == changeColor.getDecimal()) return;

        Animation.play(genericThis, "change_color", seconds, (element, progress) -> {
            textElement.setColor(startColor.progressTo(changeColor, progress));
            markDirty();
        }).onComplete(element -> {
            textElement.setColor(changeColor);
            markDirty();
        });
    }

}
