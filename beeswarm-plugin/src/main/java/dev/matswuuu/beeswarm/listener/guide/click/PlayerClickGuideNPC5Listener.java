package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerClickGuideNPC5Listener {

    @GenericEventHandler
    public void onPlayerClickGuideNPC(UserClickGuideNPCEvent event) {
        if (event.getNpcIndex() != 5) return;

        var user = event.getGamePlayer();
        if (user.getItems().containsKey(ItemName.BASIC_EGG) ||
                ObjectUtils.countNotNull(user.getBees()) > 1) {
            event.setBranchIndex(1);
        } else {
            event.setBranchIndex(0);
        }
    }

}
