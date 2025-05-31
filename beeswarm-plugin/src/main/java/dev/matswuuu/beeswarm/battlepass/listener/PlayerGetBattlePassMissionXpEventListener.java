package dev.matswuuu.beeswarm.battlepass.listener;

import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionData;
import dev.matswuuu.beeswarm.battlepass.data.BattlePassMissionPeriodData;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.battlepass.PlayerGetBattlePassMissionXpEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerGetBattlePassMissionXpEventListener
        implements BukkitEventListener<PlayerGetBattlePassMissionXpEvent> {

    BattlePassService battlePassService;

    @Override
    public void onEvent(PlayerGetBattlePassMissionXpEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var missionData = (BattlePassMissionData) event.getMission();
        battlePassService.addMissionXp(gamePlayer, missionData);
    }

}
