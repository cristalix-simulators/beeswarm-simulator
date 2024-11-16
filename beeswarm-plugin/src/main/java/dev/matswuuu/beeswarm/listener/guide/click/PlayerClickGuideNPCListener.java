package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerClickGuideNPCListener {

    GuideService guideService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onPlayerClickGuideNPC(UserClickGuideNPCEvent event) {
        var user = event.getGamePlayer();
        var npcIndex = event.getNpcIndex();
        var branchIndex = event.getBranchIndex();

        var guideState = user.getGuideState();
        guideState.setCurrentBranch(branchIndex);
        guideState.setClickedNpc(true);
        guideService.openDialogue(user.getPlayer(), npcIndex, branchIndex);
    }

}
