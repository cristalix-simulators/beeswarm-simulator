package dev.matswuuu.beeswarm.battlepass.listener.donate;

import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.core.donate.DonateService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.battlepass.PlayerSkipLevelBattlePassEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSkipLevelBattlePassEventListener
        implements BukkitEventListener<PlayerSkipLevelBattlePassEvent> {

    DonateService donateService;

    @Override
    public void onEvent(PlayerSkipLevelBattlePassEvent event) {
        var player = event.getPlayer();
        var levels = event.getLevels();

        var future = donateService.buy(player, "skip-battle-pass-level", levels).thenAccept(result -> {
            if (result != null && !result.isSuccess()) return;

            var gamePlayer = GamePlayerUtil.getGamePlayer(player);
            var battlePassData = gamePlayer.getBattlePassData();
            battlePassData.setLevel(battlePassData.getLevel() + levels);
        });
        event.setUpdateFuture(future);
    }

}
