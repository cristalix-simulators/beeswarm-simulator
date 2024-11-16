package dev.matswuuu.beeswarm.listener.guide.click;

import dev.matswuuu.beeswarm.event.user.guide.UserClickGuideNPCEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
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
