package org.matswuuu.hud;

import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class Statics {
    private static Text honeyText;
    private static ProgressBar pollenBar;

    public static void initialize() {
        honeyText = (Text) new Text()
                .setValue("0")
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);

        val honeyRectangle = (CarvedRectangle) new CarvedRectangle(3)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 25))
                .setPos(new V3(-100, 20))
                .addChild(honeyText);

        pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED.alpha(0.8))
                .setCarveSize(3)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.GREEN_LIGHT.alpha(0.8))
                .setSize(new V3(150, 25))
                .setPos(new V3(100, 20));
        pollenBar.getText().setShadow(true);

        Overlay.add(honeyRectangle, pollenBar);
    }

    public static void updateHoney(ModTransfer data) {
        honeyText.setValue(data.readString() + ".");
    }
    public static void updatePollen(ModTransfer data) {
        pollenBar.setProgress(data.readDouble());
        pollenBar.setText(data.readString() + "/" + data.readString());
    }
}
