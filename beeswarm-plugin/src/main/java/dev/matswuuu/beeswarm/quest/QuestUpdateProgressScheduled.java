package dev.matswuuu.beeswarm.quest;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.payload.UpdateQuestPayload;
import dev.matswuuu.beeswarm.quest.provider.progress.QuestProgressProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestUpdateProgressScheduled {

    Cache<UUID, Map<String, Double>> progressCache = CacheBuilder.newBuilder()
            .expireAfterWrite(1, TimeUnit.MINUTES)
            .build();

    GamePlayerService gamePlayerService;
    MessageService messageService;

    private String getKey(QuestData quest, QuestRequirement requirement, String key) {
        return quest.getName() + requirement + key;
    }

    private void updateProgress(User gamePlayer) throws ExecutionException {
        var questMap = gamePlayer.getQuests();
        var quests = questMap.getCurrentQuests().values();

        var progressMap = new HashMap<String, Map<String, Double>>();
        for (var quest : quests) {
            if (quest.getState() == QuestState.FINISHED) continue;

            for (var e : quest.getCompletedRequirements().entrySet()) {
                var requirement = e.getKey();
                var map = e.getValue();

                for (var e2 : map.entrySet()) {
                    var key = e2.getKey();
                    var completed = e2.getValue();

                    var playerId = gamePlayer.getId();
                    var cacheProgressMap = progressCache.get(playerId, HashMap::new);
                    var cacheKey = getKey(quest, requirement, key);
                    var cacheProgress = cacheProgressMap.getOrDefault(cacheKey, 0D);

                    if (cacheProgress.doubleValue() != completed.doubleValue()) {
                        cacheProgressMap.put(cacheKey, completed);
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

    public void invalidateCache(UUID playerId) {
        progressCache.invalidate(playerId);
    }

    @Async
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void updateProgress() {
        for (var gamePlayer : gamePlayerService.<User>getOnlineGamePlayers()) {
            try {
                updateProgress(gamePlayer);
            } catch (ExecutionException e) {
                log.error("Could not update quest progress for player '{}'", gamePlayer.getId(), e);
            }
        }
    }

}
