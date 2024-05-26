package org.matswuuu.hud;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class OverlayManager implements InitializableManager {

    Text honeyText = (Text) new Text()
            .setValue("0")
            .setShadow(true)
            .setOriginAndAlign(Relative.CENTER);
    ProgressBar pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.BLUE_LIGHT.alpha(0.62))
            .setCarveSize(2)
            .setOriginAndAlign(Relative.TOP)
            .setColor(Palette.BLACK.alpha(0.62))
            .setSize(new V3(150, 30))
            .setPos(new V3(100, 20));

    @Override
    public void initialize() {
        val honeyRectangle = new CarvedRectangle(2)
                .setOriginAndAlign(Relative.TOP)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 30))
                .setPos(new V3(-100, 20))
                .addChild(honeyText);

        pollenBar.getText().setShadow(true);

        Overlay.add(honeyRectangle, pollenBar);

        AdvancedModTransfer.registerChannel("bss:update_overlay", this::update);
    }

    private void update(AdvancedModTransfer data) {
        val honey = data.readDouble();
        val pollen = data.readDouble();
        val capacity = data.readDouble();

        honeyText.setValue("\uE32B " + Utils.formatNumber(honey));
        pollenBar.setProgress(pollen / capacity);
        pollenBar.setText("\uE3C7 " + Utils.formatNumber(pollen) + "/" + Utils.formatNumber(capacity));
    }

}
