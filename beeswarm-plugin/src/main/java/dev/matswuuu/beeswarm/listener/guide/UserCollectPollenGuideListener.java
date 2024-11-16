package dev.matswuuu.beeswarm.listener.guide;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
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
public class UserCollectPollenGuideListener {

    GuideService guideService;

    @GenericEventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getGamePlayer();
        var guideState = user.getGuideState();
        if (guideState.getCurrentNpc() == 2 && guideState.isClickedNpc())
            guideService.start(user, 3);
    }

}
