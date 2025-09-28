package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.BindGuiScreen;
import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.tutorial.TutorialHintElement;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialSequence;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import dev.matswuuu.beeswarm.util.TutorialId;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.manager.InteractionManager;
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

import java.util.ArrayList;
import java.util.List;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelectionMenu extends BindGuiScreen<Container> implements TutorialMenu {

    List<TutorialHintElement> hints = new ArrayList<>();
    TutorialSequence tutorialSequence;
    Bind bind;

    public WorldSelectionMenu(Bind bind, List<WorldElement> worlds) {
        super(bind.getKey());
        this.bind = bind;

        val locationText = new Text(I18N.BEESWARM_WORLD_SCREEN_LOCATIONS)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text(I18N.BEESWARM_WORLD_SCREEN_DESCRIPTION)
                .setPos(new V3(0, 32))
                .setColor(MinecraftColor.MINECRAFT_7)
                .setOriginAndAlign(Relative.TOP_LEFT);

        val layout = new GridLayout(LayoutPriority.HORIZONTAL, -1, 3, 24)
                .setPos(new V3(0, 78));

        var unlockedCount = 0;
        for (var i = 0; i < worlds.size(); i++) {
            val world = worlds.get(i);
            if (world.isUnlocked()) unlockedCount++;

            if (i == 0) {
                val worldTutorial = new TutorialHintElement(world)
                        .setText(I18N.BEESWARM_ELEMENT_WORLD_HINT_ELEMENT)
                        .setTextOriginAndAlign(Relative.RIGHT, Relative.LEFT);
                hints.add(worldTutorial);
                layout.addChild(worldTutorial);
            } else {
                layout.addChild(world);
            }
        }

        val totalLocationsText = new Text(I18n.of(I18N.BEESWARM_WORLD_SCREEN_TOTAL_LOCATIONS, unlockedCount, worlds.size()))
                .setOriginAndAlign(Relative.TOP_RIGHT);
        val totalLocationsTutorial = new TutorialHintElement(totalLocationsText)
                .setText(I18N.BEESWARM_ELEMENT_WORLD_HINT_LOCATIONS)
                .setTextOriginAndAlign(Relative.BOTTOM, Relative.TOP);
        hints.add(0, totalLocationsTutorial);

        tutorialSequence = new TutorialSequence(getTutorialId(), hints);
        rootElement = new Container()
                .setSize(new V3(876, 804))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(locationText, descriptionText, totalLocationsTutorial, layout);

        addChild(rootElement);
        init();
    }

    @Override
    public String getTutorialId() {
        return TutorialId.WORLD;
    }

    @Override
    public TutorialSequence getTutorialSequence() {
        return tutorialSequence;
    }

    @Override
    public void open() {
        this.key = bind.getKey();
        super.open();
        if (tryOpenTutorial()) {
            tutorialSequence.next();
        }
    }

    @Override
    public boolean mouseClick(InteractionManager interactionManager, int mouse) {
        onMouseClick();
        return super.mouseClick(interactionManager, mouse);
    }

}
