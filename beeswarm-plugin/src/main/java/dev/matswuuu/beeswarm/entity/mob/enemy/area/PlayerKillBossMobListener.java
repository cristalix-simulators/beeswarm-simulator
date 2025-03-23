package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.entity.mob.MobType;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.service.amulet.AmuletService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerKillBossMobListener {

    AmuletService amuletService;

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<AreaMob> event) {
        var mob = event.getMob();
        var gamePlayer = event.getGamePlayer();
        var amulets = mob.getAmulets();
        if (amulets != null) {
            amuletService.giveAmulet(gamePlayer, amulets.get().getName());
        }

        if (mob.getType() == MobType.BOSS) {
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.DEFEAT_BOSS, QuestRequirement.EMPTY_KEY, 1).callEvent();
        }
    }

}
