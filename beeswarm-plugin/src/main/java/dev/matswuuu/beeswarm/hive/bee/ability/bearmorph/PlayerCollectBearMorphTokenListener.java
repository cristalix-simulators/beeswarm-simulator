package dev.matswuuu.beeswarm.hive.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import org.springframework.stereotype.Component;

@Component
@SuppressWarnings("deprecation")
public class PlayerCollectBearMorphTokenListener {

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BearMorphAbility> event) {
        var user = event.getGamePlayer();
        var container = (MorphingBearEffectContainer) event.getToken().getContainer();
        var effectStartEvent = new UserEffectStartEvent<>(user, container);
        effectStartEvent.callEvent();

        if (!effectStartEvent.isCancelled()) {
            var player = event.getPlayer();
            var profile = PlayerUtil.setSkin(player,
                    Utils.getPngStorageUrl("entity/bear/" + container.getBear().skin()));
            PlayerUtil.getEntity(player).setProfile(profile.getGameProfile());
            player.updateProfile();
        }
    }

    @GenericEventHandler
    public void onUserEffectEnd(UserEffectEndEvent<MorphingBearEffectContainer> event) {
        var player = event.getPlayer();
        var profile = PlayerUtil.setOriginalSkin(player);
        PlayerUtil.getEntity(player).setProfile(profile.getGameProfile());
        player.updateProfile();
    }

}
