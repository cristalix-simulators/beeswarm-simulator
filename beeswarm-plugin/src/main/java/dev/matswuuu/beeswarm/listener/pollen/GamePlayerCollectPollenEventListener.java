package dev.matswuuu.beeswarm.listener.pollen;

import dev.matswuuu.beeswarm.event.user.pollen.GamePlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerCollectPollenEventListener {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerCollectPollenEvent event) {
        var gamePlayer = event.getGamePlayer();
        var pollen = event.getPollen();
        var fieldName = event.getField().getName();
        var flowerBlock = event.getFlowerBlock();
        var flowerColor = flowerBlock.getColor();

        var fieldRequirementColorPollen = QuestRequirement.valueOf("COLLECT_%s_POLLEN_FROM_FIELD".formatted(flowerColor));
        new UserCompleteTaskEvent(gamePlayer, fieldRequirementColorPollen, fieldName, pollen).callEvent();
        var requirementColorPollen = QuestRequirement.valueOf("COLLECT_%s_POLLEN".formatted(flowerColor));
        new UserCompleteTaskEvent(gamePlayer, requirementColorPollen, pollen).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_ANY_POLLEN, pollen).callEvent();

        if (flowerBlock.getGooRemoveTime() > 0) {
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_GOO_FROM_FIELD, fieldName, pollen).callEvent();
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_GOO, pollen).callEvent();
        }

        var userLeaderboardData = gamePlayer.getLeaderboardData();
        userLeaderboardData.merge(LeaderboardKey.valueOf("%s_POLLEN".formatted(flowerColor)), pollen, Double::sum);
    }

}
