package dev.matswuuu.beeswarm.entity.mob.enemy.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.entity.mob.EnemyMobService;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerDefeatEnemyMobEventListener {

    RewardService rewardService;
    EnemyMobService enemyMobService;
    GuideService guideService;

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var mob = event.getMob();
        mob.setAlive(false);
        mob.setDeathTime(System.currentTimeMillis());

        rewardService.reward(gamePlayer,
                I18n.of(I18N.BEESWARM_CHAT_REWARD_MOB_DEFEAT, I18NPattern.MOB_GENITIVE_PATTERN.formatted(mob.getName())),
                I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_MOB_DEFEAT,
                mob.getReward());

        var mobName = mob.getName();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.KILL_MOB, mobName, 1).callEvent();
        log.info("{} killed {}", gamePlayer.getId(), mobName);

        if (mobName.contains("ladybug")) {
            guideService.completeRequirement(gamePlayer, "kill-ladybug", 1);
        } else if (mobName.contains("rhino")) {
            guideService.completeRequirement(gamePlayer, "kill-rhino-beetle", 1);
        }

        mob.getEntity().die();
        if (gamePlayer.getMobs().contains(mob)) {
            enemyMobService.updateMobInfo(gamePlayer, mob);
        }
    }

}
