package dev.matswuuu.beeswarm.hud;

import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class OverlayManager implements InitializableManager {

    Text honeyText = (Text) new Text()
            .setShadow(true)
            .setOriginAndAlign(Relative.CENTER);
    ProgressBar pollenBar = (ProgressBar) new ProgressBar(0, 0, Palette.BLUE_LIGHT.alpha(0.62))
            .setCarveSize(2)
            .setColor(Palette.BLACK.alpha(0.62))
            .setSize(new V3(150, 30))
            .setOriginAndAlign(Relative.RIGHT);

    @NonFinal
    boolean previousState;

    @Override
    public void initialize() {
        val honeyRectangle = new CarvedRectangle(2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 30))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(honeyText);
        pollenBar.getText().setShadow(true);
        val container = new Container()
                .setSize(new V3(360, 30))
                .setPos(new V3(0, 20))
                .setOriginAndAlign(Relative.TOP)
                .addChild(honeyRectangle, pollenBar);

        Overlay.add(container);

        AdvancedModTransfer.registerChannel("bss:update_overlay", this::update);

        val defaultY = container.getPos().getY();
        Enginex.registerEvent(GameTickPre.class, event -> {
            if (Enginex.getCurrentScreen() != null) return;

            val settingsManager = Enginex.getClientApi().settingsManager();
            val key = settingsManager.getBindingByName("key.playerlist").getKeyCode();
            val state = Keyboard.isKeyDown(key);
            if (state == previousState) return;
            previousState = state;

            val pos = container.getPos();
            val scale = container.getScale();
            if (state)
                Animation.play(container, "hide", 0.15, (e, progress) -> {
                    pos.setY(defaultY * (1 - progress));
                    scale.set(1 - progress);
                    e.setAlpha(1 - progress);
                });
            else
                Animation.play(container, "hide", 0.15, (e, progress) -> {
                    pos.setY(defaultY * progress);
                    scale.set(progress);
                    e.setAlpha(progress);
                });
        });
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
