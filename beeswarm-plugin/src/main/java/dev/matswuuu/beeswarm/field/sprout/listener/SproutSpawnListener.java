package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import org.springframework.stereotype.Component;

@Component
public class SproutSpawnListener {

    @GenericEventHandler
    public void onSproutSpawn(UserSproutSpawnEvent event) {
        var summoner = event.getGamePlayer();
        var fieldName = I18NPattern.PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN.formatted(event.getField().getName());
        var sproutName = I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN.formatted(event.getSprout().getName());

        if (summoner == null)
            I18n.broadcastTranslatableMessage(I18N.BEESWARM_SPROUT_SPAWNED, sproutName, fieldName);
        else
            I18n.broadcastTranslatableMessage(I18N.BEESWARM_SPROUT_PLAYERSPAWNED,
                    summoner.getPlayer().getName(), sproutName, fieldName);
    }

}
