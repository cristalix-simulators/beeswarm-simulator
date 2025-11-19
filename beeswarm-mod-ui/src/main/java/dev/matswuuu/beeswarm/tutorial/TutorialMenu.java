package dev.matswuuu.beeswarm.tutorial;

import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import lombok.val;

public interface TutorialMenu extends TutorialHandler {

    @Override
    default void onMouseClick() {
        if (Enginex.getCurrentModal() != null) return;
        TutorialHandler.super.onMouseClick();
    }

    @Override
    default boolean tryOpenTutorial() {
        val screen = (AbstractGuiScreen) this;
        if (screen instanceof GuiScreenResize) {
            val resize = (GuiScreenResize<?>) screen;
            val button = resize.getElementById("tutorial-button");
            if (button != null) resize.updateResize(button, false);
        }

        return TutorialHandler.super.tryOpenTutorial();
    }

    @Override
    default void init() {
        val tutorialId = getTutorialId();
        val tutorialSequence = getTutorialSequence();
        val screen = (AbstractGuiScreen) this;
        screen.addModal(TutorialService.get().tutorialModal(screen));

        Button button;
        if (tutorialId.isEmpty()) {
            button = TutorialService.get().infoButton(tutorialSequence);
        } else {
            button = TutorialService.get().infoButton(tutorialId, tutorialSequence);
        }
        screen.addChild(button);

        if (screen instanceof GuiScreenResize) {
            val resize = (GuiScreenResize<?>) screen;
            resize.updateResize(button, false);
        }
    }

}
