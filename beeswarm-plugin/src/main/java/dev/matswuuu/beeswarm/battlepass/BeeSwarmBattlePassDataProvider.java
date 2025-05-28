package dev.matswuuu.beeswarm.battlepass;

import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.wada.menu.battlepass.BattlePassDataProvider;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmBattlePassDataProvider implements BattlePassDataProvider {

    BattlePassConfiguration configuration;

    @Override
    public CompletableFuture<BattlePassData> apply(Player player) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(player);


        new BattlePassData()


        return null;
    }

}
