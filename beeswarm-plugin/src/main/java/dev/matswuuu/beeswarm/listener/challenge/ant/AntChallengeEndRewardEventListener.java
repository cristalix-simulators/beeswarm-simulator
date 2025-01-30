package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.reward.Reward;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.service.reward.RewardService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.library.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AntChallengeEndRewardEventListener {

    RewardService rewardService;
    AntChallengeConfiguration challengeConfiguration;

    @GenericEventHandler
    public void onEvent(AntChallengeEndEvent event) {
        var gamePlayer = event.getGamePlayer();
        var data = event.getData();
        var score = data.getScore();

        gamePlayer.getLeaderboardData().compute(
                LeaderboardKey.ANT_CHALLENGE_SCORE, (_, v) -> v == null ? score : Math.max(v, score));

        var amulet = challengeConfiguration.getRewards().floorEntry(score + 1).getValue();
        var reward = new Reward().amulets(amulet);
        rewardService.reward(gamePlayer, I18N.BEESWARM_CHALLENGE_ANT_REWARD, reward);
    }

}
