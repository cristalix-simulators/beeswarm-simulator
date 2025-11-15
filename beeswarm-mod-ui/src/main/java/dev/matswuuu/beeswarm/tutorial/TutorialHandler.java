package dev.matswuuu.beeswarm.tutorial;

import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.screen.AbstractGuiScreen;
import lombok.val;

public interface TutorialHandler {

    default String getTutorialId() {
        return "";
    }

    default TutorialSequence getTutorialSequence() {
        return null;
    }

    default void onMouseClick() {
        val tutorialSequence = getTutorialSequence();
        if (tutorialSequence == null) return;

        val current = tutorialSequence.getCurrent();
        if (current != null) {
            tutorialSequence.next();
        }
    }

    default boolean tryOpenTutorial() {
        val tutorialId = getTutorialId();
        if (!tutorialId.isEmpty()) {
            return TutorialService.get().open(tutorialId, false);
        } else {
            return false;
        }
    }

    void init();

}
