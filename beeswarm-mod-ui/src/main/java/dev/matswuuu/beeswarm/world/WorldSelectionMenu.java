package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.BindGuiScreen;
import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import lombok.var;

import java.util.List;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelectionMenu extends BindGuiScreen<Container> {

    Bind bind;

    public WorldSelectionMenu(Bind bind, List<WorldElement> worlds) {
        super(bind.getKey());
        this.bind = bind;

        val locationText = new Text(I18N.BEESWARM_WORLD_SCREEN_LOCATIONS)
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text(I18N.BEESWARM_WORLD_SCREEN_DESCRIPTION)
                .setScale(1.16)
                .setPos(new V3(0, 32))
                .setColor(MinecraftColor.MINECRAFT_7)
                .setOriginAndAlign(Relative.TOP_LEFT);

        val layout = new GridLayout(LayoutPriority.HORIZONTAL, -1, 3, 24)
                .setPos(new V3(0, 78));

        var unlockedCount = 0;
        for (val world : worlds) {
            if (world.isUnlocked()) unlockedCount++;
            layout.addChild(world);
        }

        val totalLocationsText = new Text(I18n.of(I18N.BEESWARM_WORLD_SCREEN_TOTAL_LOCATIONS, unlockedCount, worlds.size()))
                .setScale(1.16)
                .setOriginAndAlign(Relative.TOP_RIGHT);;

        rootElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsText, layout);

        val button = TutorialService.get().infoButton("world");
        addChild(rootElement, button);
        addModal(TutorialService.get().tutorialModal(this));
    }

    @Override
    public void open() {
        this.key = bind.getKey();
        super.open();
        TutorialService.get().open("world", false);
    }

}
