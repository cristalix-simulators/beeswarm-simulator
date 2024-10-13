package dev.matswuuu.beeswarm.mod.hud.top;

import dev.matswuuu.beeswarm.I18N;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBar extends Container {

    Text honeyText;
    ProgressBar pollenBar;

    @NonFinal
    boolean previousState;
    @NonFinal
    boolean hide;

    public TopBar() {
        honeyText = new Text()
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);
        val honeyRectangle = new CarvedRectangle(2, 2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 24))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(honeyText)
                .setTooltip(I18N.BEESWARM_OVERLAY_HONEY);

        pollenBar = new ProgressBar(0, 0, Palette.BLUE_LIGHT.alpha(0.62))
                .setCarveSize(2)
                .setOutline(2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(150, 24))
                .setOriginAndAlign(Relative.RIGHT)
                .setTooltip(I18N.BEESWARM_OVERLAY_POLLEN);
        pollenBar.getTextElement().setShadow(true);

        setSize(new V3(332, 24));
        setPos(new V3(0, 16));
        setOriginAndAlign(Relative.TOP);
        addChild(honeyRectangle, pollenBar);

        val defaultY = pos.getY();
        registerEvent(PreTickEvent.class, event -> {
            val settingsManager = Enginex.getClientApi().settingsManager();
            val key = settingsManager.getBindingByName("key.playerlist").getKeyCode();
            val state = Keyboard.isKeyDown(key);

            if (state == previousState) return;
            previousState = state;

            if (!state && hide) {
                hide = false;
                Animation.play(this, "show", 0.1, (e, progress) -> {
                    setPosY(defaultY * progress);
                    setAlpha(progress);
                });
            } else if (Enginex.getScreen() == null && state && !hide) {
                hide = true;
                Animation.play(this, "hide", 0.1, (e, progress) -> {
                    setPosY(defaultY * (1 - progress));
                    setAlpha(1 - progress);
                });
            }
        });
    }

}
