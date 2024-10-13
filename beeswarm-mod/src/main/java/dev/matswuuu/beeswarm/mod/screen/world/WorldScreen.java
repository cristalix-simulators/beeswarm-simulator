package dev.matswuuu.beeswarm.mod.screen.world;

import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldScreen extends BindGuiScreen {

    Text totalLocationsText;
    GridLayout layout;
    Container backgroundElement;

    @NonFinal
    int total;

    public WorldScreen(int key) {
        super(key);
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

        layout = new GridLayout(LayoutPriority.HORIZONTAL, -1, 3, 24)
                .setPos(new V3(0, 78))
                .setOriginAndAlign(Relative.TOP);

        backgroundElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsText, layout);

        addChild(backgroundElement);
    }

    public void setUnlocked(long unlocked) {
        totalLocationsText.setValue(I18n.of("beeswarm.world.screen.total-locations", unlocked, total));
    }

    public void addWorld(boolean unlocked, String name, String localizedName, String description) {
        layout.addChild(new WorldElement(unlocked, name, localizedName, description));
    }

    @Override
    public void open() {
        if (Animation.hasAnimation(backgroundElement, "open-close")) return;
        layout.clearChilds();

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
