package dev.matswuuu.beeswarm.mod.screen.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.i18n.I18n;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldScreen extends BindGuiScreen<Container> {

    Text totalLocationsText;
    GridLayout layout;

    @NonFinal
    int total;

    public WorldScreen(int key) {
        super(key);
        val locationText = new Text(I18N.BEESWARM_WORLD_SCREEN_LOCATIONS)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text(I18N.BEESWARM_WORLD_SCREEN_DESCRIPTION)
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

        mainElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsText, layout);

        addChild(mainElement);
    }

    public void setUnlocked(long unlocked) {
        totalLocationsText.setValue(
                I18n.of(I18N.BEESWARM_WORLD_SCREEN_TOTAL_LOCATIONS, unlocked, total));
    }

    public void addWorld(boolean unlocked, String name, String localizedName, String description) {
        layout.addChild(new WorldElement(unlocked, name, localizedName, description));
    }

    @Override
    public void open() {
        super.open();
        layout.clearChilds();
    }

}
