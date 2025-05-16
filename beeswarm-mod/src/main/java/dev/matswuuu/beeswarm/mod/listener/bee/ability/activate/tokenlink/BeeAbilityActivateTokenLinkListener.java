package dev.matswuuu.beeswarm.mod.listener.bee.ability.activate.tokenlink;

import dev.matswuuu.beeswarm.mod.data.token.Ability;
import dev.matswuuu.beeswarm.mod.event.bee.ability.BeeAbilityActivateEvent;
import dev.matswuuu.beeswarm.mod.service.token.TokenService;
import dev.matswuuu.beeswarm.mod.utils.line.Line;
import dev.matswuuu.beeswarm.mod.utils.line.LineDrawer;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.color.palette.Palette;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeAbilityActivateTokenLinkListener implements EventListener<BeeAbilityActivateEvent> {

    TokenService tokenService;

    @Override
    public Class<BeeAbilityActivateEvent> getEventClass() {
        return BeeAbilityActivateEvent.class;
    }

    @Override
    public void onEvent(BeeAbilityActivateEvent event) {
        if (!event.getAbility().equals("token-link")) return;

        val startPoint = event.getData().readV3();

        for (val token : tokenService.getTokens(Ability.class)) {
            token.onCollect(null);
            tokenService.removeToken(token.getUuid());
            val line = new Line(startPoint, token.getPos().add(0, 0.5, 0), 3,
                    Palette.WHITE, 1500, TimeUnit.MILLISECONDS);
            LineDrawer.add(line);
        }
    }

}
