package dev.matswuuu.beeswarm.listener.guide;

import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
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
public class UserEndQuestGuideListener {

    GuideService guideService;

    @GenericEventHandler
    public void onUserEndQuest(UserEndQuestEvent event) {
        var user = event.getGamePlayer();
        if (user.getGuideState().getCurrentNpc() == 6)
            guideService.start(user, 7);
    }

}
