package dev.matswuuu.beeswarm.bee.ability.listener.bearmorph;

import dev.matswuuu.beeswarm.data.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.event.effect.EffectEndEvent;
import dev.matswuuu.beeswarm.event.effect.EffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.hive.bee.ability.bearmorph.BearMorphAbility;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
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
        new EffectStartEvent<>(user, token).callEvent();
        PlayerUtil.setSkin(user.getPlayer(), Utils.getPngStorageUrl("entity/bear/" + token.getSkin()));
    }

    @GenericEventHandler
    public void onUserEffectEnd(EffectEndEvent<StackableEffectContainer> event) {
        if (!event.getStative().getEffectId().contains("bear")) return;
        var player = event.getPlayer();
        gamePlayerService.setOriginalSkin(player);
    }

}
