package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerClickGuideNPC6Listener {

    @GenericEventHandler
    public void onPlayerClickGuideNPC(UserClickGuideNPCEvent event) {
        if (event.getNpcIndex() != 6) return;

        var user = event.getGamePlayer();
        var quests = user.getQuests();
        if (!quests.getCompletedQuests().isEmpty()) event.setBranchIndex(2);
        else if (!quests.getCurrentQuests().isEmpty()) event.setBranchIndex(1);
        else event.setBranchIndex(0);
    }

}
