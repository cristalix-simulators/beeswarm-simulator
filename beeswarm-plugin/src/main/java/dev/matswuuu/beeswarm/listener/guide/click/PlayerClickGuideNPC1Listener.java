package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerClickGuideNPC1Listener {

    @GenericEventHandler
    public void onPlayerClickGuideNPC(UserClickGuideNPCEvent event) {
        if (event.getNpcIndex() != 1) return;
        var bees = ObjectUtils.countNotNull(event.getGamePlayer().getBees());
        event.setBranchIndex(bees > 0 ? 1 : 0);
    }

}
