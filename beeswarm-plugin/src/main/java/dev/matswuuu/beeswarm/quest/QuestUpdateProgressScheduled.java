package dev.matswuuu.beeswarm.quest;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.payload.UpdateQuestPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestUpdateProgressScheduled {

    Cache<String, Double> progressCache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();
    GamePlayerService gamePlayerService;
    MessageService messageService;

    private String getKey(UUID playerId, QuestData quest, QuestRequirement requirement, String key) {
        return playerId + quest.getName() + requirement + key;
    }

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void updateProgress() {
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            var quests = gamePlayer.getQuests().getCurrentQuests().values();

            var progressMap = new HashMap<String, Map<String, Double>>();
            for (var quest : quests) {
                if (quest.getState() == QuestState.FINISHED) continue;

                for (var e : quest.getCompletedRequirements().entrySet()) {
                    var requirement = e.getKey();
                    var map = e.getValue();

                    for (var e2 : map.entrySet()) {
                        var key = e2.getKey();
                        var completed = e2.getValue();

                        var cacheKey = getKey(gamePlayer.getId(), quest, requirement, key);
                        var cacheProgress = progressCache.getIfPresent(cacheKey);
                        if (cacheProgress == null || cacheProgress.doubleValue() != completed.doubleValue()) {
                            progressCache.put(cacheKey, completed);
                            progressMap.computeIfAbsent(quest.getName(), _ -> new HashMap<>())
                                    .put(requirement + ":" + key, completed);
                        }
                    }
                }
            }

            if (!progressMap.isEmpty()) {
                var payload = new UpdateQuestPayload(progressMap);
                messageService.send(gamePlayer, MessageChannel.QUEST_UPDATE, payload);
            }
        }
    }

}
