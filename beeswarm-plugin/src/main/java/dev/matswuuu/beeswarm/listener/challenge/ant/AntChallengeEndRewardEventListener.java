package dev.matswuuu.beeswarm.listener.challenge.ant;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.challenge.ant.AntChallengeEndEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.structure.antaccessor.AntChallengeConfiguration;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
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

        var rewards = challengeConfiguration.getRewards().floorEntry(score + 1).getValue();
        rewardService.reward(gamePlayer,
                I18N.BEESWARM_CHAT_REWARD_ANT_CHALLENGE,
                I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_ANT_CHALLENGE,
                rewards);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.REACH_ANT_CHALLENGE_SCORE, score).callEvent();
    }

}
