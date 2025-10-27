package dev.matswuuu.beeswarm.listener.pollen;

import dev.matswuuu.beeswarm.event.user.pollen.PlayerCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.field.flower.FlowerStateKey;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerCollectPollenEventListener {

    BeeSwarmGamePlayerService playerService;

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(PlayerCollectPollenEvent event) {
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

        if (flowerBlock.containsState(FlowerStateKey.GOO)) {
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_GOO_FROM_FIELD, fieldName, pollen).callEvent();
            new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COLLECT_GOO, pollen).callEvent();
        }

        var key = LeaderboardKey.valueOf("%s_POLLEN".formatted(flowerColor));
        playerService.addLeaderboardData(gamePlayer, key, pollen);
    }

}
