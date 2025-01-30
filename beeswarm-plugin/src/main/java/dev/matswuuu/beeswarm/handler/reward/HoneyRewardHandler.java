package dev.matswuuu.beeswarm.handler.reward;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HoneyRewardHandler implements RewardHandler {

    BeeSwarmGamePlayerService playerService;

    @NotNull
    @Override
    public Collection<BaseComponent> handle(User user, Reward reward) {
        var honey = reward.getData().get(LeaderboardKey.HONEY);
        if (honey == null) return Set.of();

        playerService.addHoney(user, honey);

        var i18n = I18n.of(I18N.BEESWARM_UTIL_REWARD_HONEY, Utils.formatNumber(honey));
        return Set.of(new TranslatableComponent(i18n));
    }

}
