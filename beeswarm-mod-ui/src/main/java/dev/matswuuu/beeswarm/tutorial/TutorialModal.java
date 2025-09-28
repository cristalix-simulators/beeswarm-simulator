package dev.matswuuu.beeswarm.tutorial;

import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.manager.InteractionManager;
import lombok.val;

public class TutorialModal extends GuiModal implements TutorialHandler {

    @Override
    public void init() {
        val tutorialId = getTutorialId();
        val tutorialSequence = getTutorialSequence();

        Button button;
        if (tutorialId.isEmpty()) {
            button = TutorialService.get().infoButton(tutorialSequence);
        } else {
            button = TutorialService.get().infoButton(tutorialId, tutorialSequence);
        }
        addChild(button);
    }

    @Override
    public boolean mouseClick(InteractionManager interactionManager, int mouse) {
        onMouseClick();
        return super.mouseClick(interactionManager, mouse);
    }

}
