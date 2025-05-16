package dev.matswuuu.beeswarm.mod.screen.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.screen.BindGuiScreen;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.Container;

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
                .setPos(new V3(0, 78));

        rootElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsText, layout);

        addChild(rootElement);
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
        layout.clearChildren();
    }

}
