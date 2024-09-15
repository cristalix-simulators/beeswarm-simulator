package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N2;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

@Component
public class SproutSpawnListener {

    @GenericEventHandler
    public void onSproutSpawn(UserSproutSpawnEvent event) {
        var summoner = event.getGamePlayer();
        var fieldName = event.getField().getLocalizedName();
        var sproutName = I18N2.SPROUT_LOCALIZED_NAME_PATTERN.formatted(event.getSprout().getName());

        if (summoner == null)
            I18n.broadcastTranslatableMessage("beeswarm.sprout.spawned", sproutName, fieldName);
        else
            I18n.broadcastTranslatableMessage("beeswarm.sprout.playerspawned",
                    summoner.getPlayer().getName(), sproutName, fieldName);
    }

}
