package org.matswuuu.hud;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Statics {
    Text honeyText = (Text) new Text()
            .setValue("0")
            .setShadow(true)
            .setOriginAndAlign(Relative.CENTER);
    ProgressBar pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.RED_LIGHT.alpha(0.8))
            .setCarveSize(3)
            .setOriginAndAlign(Relative.TOP)
            .setColor(Palette.GREEN_LIGHT.alpha(0.8))
            .setSize(new V3(150, 25))
            .setPos(new V3(100, 20));

    Text statsText = (Text) new Text()
            .setSize(new V3(200, 700))
            .setPos(new V3(-10, 10))
            .setOriginAndAlign(Relative.TOP_RIGHT);

    public Statics() {
        val honeyRectangle = (CarvedRectangle) new CarvedRectangle(3)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 25))
                .setPos(new V3(-100, 20))
                .addChild(honeyText);

        pollenBar.getText().setShadow(true);

        Overlay.add(honeyRectangle, pollenBar, statsText);

        ModTransfer.registerChannel("bss:update_honey", this::updateHoney);
        ModTransfer.registerChannel("bss:update_pollen", this::updatePollen);
        ModTransfer.registerChannel("bss:update_stats", this::updateStats); // todo: remove
    }

    public void updateHoney(ModTransfer data) {
        honeyText.setValue(data.readString() + ".");
    }

    public void updatePollen(ModTransfer data) {
        pollenBar.setProgress(data.readDouble());
        pollenBar.setText(data.readString() + "/" + data.readString());
    }

    public void updateStats(ModTransfer data) {
        statsText.setValue(data.readString());
    }
}
