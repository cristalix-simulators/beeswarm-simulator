package dev.matswuuu.beeswarm.listener.bee.ability.bearmorph;

import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.bearmorph.BearMorphAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.bearmorph.MorphingBearEffectContainer;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectBearMorphTokenListener {

    GamePlayerService gamePlayerService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<BearMorphAbility> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        new UserEffectStartEvent<>(user, token).callEvent();
        PlayerUtil.setSkin(user.getPlayer(), Utils.getPngStorageUrl("entity/bear/" + token.getSkin()));
    }

    @GenericEventHandler
    public void onUserEffectEnd(UserEffectEndEvent<MorphingBearEffectContainer> event) {
        var player = event.getPlayer();
        gamePlayerService.setOriginalSkin(player);
    }

}
