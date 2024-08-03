package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.SproutManager;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserCollectPollenListener implements Listener {

    SproutManager sproutManager;

    @GenericEventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var uuid = event.getGamePlayer().getId();
        var pollen = (long) event.getPollen();

        for (var sprout : sproutManager.getSprouts().values())
            sprout.getCollected().merge(uuid, pollen, Long::sum);
    }

}
