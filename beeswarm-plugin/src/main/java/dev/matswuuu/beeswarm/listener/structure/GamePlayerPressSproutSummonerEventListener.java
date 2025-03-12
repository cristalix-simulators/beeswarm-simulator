package dev.matswuuu.beeswarm.listener.structure;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.service.structure.sproutsummoner.SproutSummonerService;
import dev.matswuuu.beeswarm.structure.sproutsummoner.SproutSummonerStructure;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerPressSproutSummonerEventListener {

   SproutSummonerService sproutSummonerService;

    @GenericEventHandler
    public void onEvent(UserPressStructureEvent<SproutSummonerStructure> event) {
        var gamePlayer = event.getGamePlayer();
        var requiredBees = event.getStructure().getBees();
        var summoned = sproutSummonerService.summon(gamePlayer, requiredBees);
        event.setCancelled(!summoned);
    }

}
