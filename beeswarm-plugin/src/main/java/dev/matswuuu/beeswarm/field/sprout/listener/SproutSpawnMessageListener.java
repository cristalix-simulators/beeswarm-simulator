package dev.matswuuu.beeswarm.field.sprout.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.field.sprout.UserSproutSpawnEvent;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import gg.cristalix.wada.color.palette.Palette;
import org.springframework.stereotype.Component;

@Component
public class SproutSpawnMessageListener {

    @GenericEventHandler
    public void onEvent(UserSproutSpawnEvent event) {
        var summoner = event.getGamePlayer();
        var fieldName = I18NPattern.PREPOSITIONAL_FIELD_LOCALIZED_NAME_PATTERN.formatted(event.getField().getName());
        var sproutName = I18NPattern.SPROUT_LOCALIZED_NAME_PATTERN.formatted(event.getSprout().getName());

        if (summoner == null) {
            MessageUtil.sendAll(Palette.GREEN_LIGHT, I18N.BEESWARM_SPROUT_SPAWNED,
                    sproutName, fieldName);
        } else {
            MessageUtil.sendAll(Palette.GREEN_LIGHT, I18N.BEESWARM_SPROUT_PLAYERSPAWNED,
                    summoner.getPlayer().getName(), sproutName, fieldName);
        }
    }

}
