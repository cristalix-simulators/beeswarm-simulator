package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.AbstractAbility;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLink;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.payload.token.TokensRemovePayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TokenService {

    Map<AbstractToken, Integer> active = new ConcurrentHashMap<>();
    SchedulerService schedulerService;
    GamePlayerService gamePlayerService;
    FieldService fieldService;
    MessageService messageService;

    private User getNearestPlayer(AbstractToken token) {
        var gamePlayers = gamePlayerService.<User>getOnlineGamePlayers();
        var tokenWorld = token.getLocation().getWorld();
        var tokenBB = token.getBoundingBox();

        User gamePlayer = null;
        for (var v : gamePlayers) {
            if (!token.canCollect(v.getId())) continue;

            var player = v.getPlayer();
            if (!player.getWorld().equals(tokenWorld)) continue;

            var playerBB = PlayerUtil.getEntity(player).boundingBox;
            if (tokenBB.intersects(playerBB)) {
                gamePlayer = v;
                break;
            }
        }

        return gamePlayer;
    }

    @Scheduled(fixedRate = 5)
    public void tick() {
        var iterator = active.entrySet().iterator();
        while (iterator.hasNext()) {
            var e = iterator.next();

            var token = e.getKey();
            if (token.isExpired()) {
                iterator.remove();
                continue;
            }

            var gamePlayer = getNearestPlayer(token);
            if (gamePlayer != null) {
                iterator.remove();
                var bee = gamePlayer.getBees().get(e.getValue());
                var flowerBlock = fieldService.getFlowerBlock(token.getLocation());
                schedulerService.runTask(() ->
                        new UserCollectTokenEvent<>(gamePlayer, token, bee, flowerBlock).callEvent());
            }
        }
    }

    public void spawnToken(AbstractToken token, int beeIndex) {
        active.put(token, beeIndex);
    }

    public Set<AbstractToken> getActiveTokens(User gamePlayer, Predicate<AbstractToken> filter) {
        var playerId = gamePlayer.getId();
        return active.keySet().stream()
                .filter(token -> token.canCollect(playerId))
                .filter(filter)
                .collect(Collectors.toSet());
    }

    public void collect(User gamePlayer, Collection<AbstractToken> tokens) {
        for (var token : tokens) {
            var beeIndex = active.remove(token);
            if (beeIndex == null) continue;

            if (token instanceof TokenLink) continue;
            if (!(token instanceof AbstractAbility)) continue;

            var bee = gamePlayer.getBees().get(beeIndex);
            var flowerBlock = fieldService.getFlowerBlock(token.getLocation());
            new UserCollectTokenEvent<>(gamePlayer, token, bee, flowerBlock).callEvent();
        }
    }

    public void collectAll(User gamePlayer) {
        collect(gamePlayer, getActiveTokens(gamePlayer, _ -> true));
    }

    public void removeClientTokens(User gamePlayer, Collection<AbstractToken> tokens) {
        var ids = tokens.stream()
                .map(AbstractToken::getId)
                .collect(Collectors.toSet());
        var payload = new TokensRemovePayload(ids);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.TOKENS_REMOVE,
                payload, JsonMessageSerializer.class);
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserCollectToken(UserCollectTokenEvent<?> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();

        new UserCompleteTaskEvent(user,
                QuestRequirement.COLLECT_ABILITY, token.getName(), 1L).callEvent();
        new UserCompleteTaskEvent(user,
                QuestRequirement.COLLECT_ABILITY, QuestRequirement.EMPTY_KEY, 1L).callEvent();

        log.debug("{} collected token {}", user.getId(), token.getName());
    }

}
