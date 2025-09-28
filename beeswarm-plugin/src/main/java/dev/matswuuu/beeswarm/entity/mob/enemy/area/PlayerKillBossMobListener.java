package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.MobType;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerKillBossMobListener {

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<AreaMob> event) {
        var mob = event.getMob();
        var gamePlayer = event.getGamePlayer();

        if (mob.getType() == MobType.BOSS) {
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DEFEAT_BOSS, QuestRequirement.EMPTY_KEY, 1).callEvent();
        }
    }

}
