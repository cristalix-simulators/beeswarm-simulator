package dev.matswuuu.beeswarm.battlepass.listener;

import dev.matswuuu.beeswarm.battlepass.BattlePassService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.battlepass.PlayerClaimBattlePassItemEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerClaimBattlePassItemEventListener
        implements BukkitEventListener<PlayerClaimBattlePassItemEvent> {

    BattlePassService battlePassService;

    @Override
    public void onEvent(PlayerClaimBattlePassItemEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var level = event.getLevel();
        var tier = event.getTier();
        battlePassService.rewardPlayer(gamePlayer, level, tier);
    }

}
