package dev.matswuuu.beeswarm.screen.world;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldScreen extends GuiScreen {

    @Getter
    int key = Keyboard.KEY_1;
    Text totalLocationsText;
    VerticalScrollView<GridLayout> scroll;
    Container backgroundElement;

    @NonFinal
    int total;

    public WorldScreen() {
        val locationText = new Text("beeswarm.world.screen.locations")
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text("beeswarm.world.screen.description")
                .setScale(1.16)
                .setPos(new V3(0, 32))
                .setColor(Palette.GREY_LIGHT)
                .setOriginAndAlign(Relative.TOP_LEFT);

        totalLocationsText = new Text()
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_RIGHT);

        scroll = new VerticalScrollView<>(GridLayout.class)
                .setDisableBarOnInactive(true)
                .setSize(new V3(876, 726))
                .setPos(new V3(0, 78))
                .setOriginAndAlign(Relative.TOP);
        scroll.getLayout()
                .setColumns(3)
                .setSpacing(20);
        scroll.getHandle()
                .setColor(Palette.GREY.alpha(0.62));
        scroll.getBar()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setPos(new V3(22, 1));

        backgroundElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsText, scroll);

        addChild(backgroundElement);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if (code == key) close();
        else super.keyTyped(screen, c, code);
    }

    public void setUnlocked(long unlocked) {
        totalLocationsText.setValue(I18n.of("beeswarm.world.screen.total-locations", unlocked, total));
    }

    public void addWorld(boolean unlocked, String name, String localizedName, String description) {
        scroll.addChild(new WorldElement(unlocked, name, localizedName, description));
    }

    public void open() {
        if (Animation.hasAnimation(backgroundElement, "open-close")) return;

        scroll.clearChilds();

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

}
