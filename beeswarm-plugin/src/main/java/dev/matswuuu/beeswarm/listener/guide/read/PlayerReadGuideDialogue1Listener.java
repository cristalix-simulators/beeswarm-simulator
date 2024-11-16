package dev.matswuuu.beeswarm.listener.guide.read;

import dev.matswuuu.beeswarm.event.user.guide.UserReadGuideDialogueEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerReadGuideDialogue1Listener {

    GuideService guideService;

    @GenericEventHandler
    public void onPlayerReadGuideDialogue(UserReadGuideDialogueEvent event) {
        var npcIndex = event.getNpcIndex();
        if (npcIndex == 1 && event.getBranchIndex() == 1)
            guideService.start(event.getGamePlayer(), 2);
    }

}
