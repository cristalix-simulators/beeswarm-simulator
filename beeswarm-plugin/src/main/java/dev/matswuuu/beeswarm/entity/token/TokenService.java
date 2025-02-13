package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLink;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TokenService {

    Collection<AbstractToken> active = new HashSet<>();
    GamePlayerService gamePlayerService;
    FieldService fieldService;

    private User getNearestPlayer(AbstractToken token) {
        var gamePlayers = gamePlayerService.getOnlineGamePlayers(User.class);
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

    @BukkitSync
    @Scheduled(fixedRate = 50)
    public void tick() {
        for (var token : Set.copyOf(active)) {
            if (token.isExpired()) {
                active.remove(token);
                continue;
            }

            var gamePlayer = getNearestPlayer(token);
            if (gamePlayer != null) {
                var flowerBlock = fieldService.getFlowerBlock(token.getLocation());
                new UserCollectTokenEvent<>(gamePlayer, token, flowerBlock).callEvent();
            }
        }
    }

    @GenericEventHandler
    public void onTokenSpawn(TokenSpawnEvent<?> event) {
        active.add(event.getToken());
    }

    @GenericEventHandler
    public void onUserTokenSpawn(UserTokenSpawnEvent<?> event) {
        var token = event.getToken();
        var playerId = event.getGamePlayer().getId();
        token.getAvailablePlayers().add(playerId);
        active.add(token);
    }

    public void removeToken(AbstractToken token) {
        active.remove(token);
        if (token instanceof Public publicToken) publicToken.remove();
    }

    public void collectAll(Player player) {
        var playerId = player.getUniqueId();
        for (var token : Set.copyOf(active)) {
            if (token instanceof TokenLink || !token.canCollect(playerId)) continue;

            var flowerBlock = fieldService.getFlowerBlock(token.getLocation());
            new UserCollectTokenEvent<>(GamePlayerUtil.getGamePlayer(player), token, flowerBlock).callEvent();
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserCollectsToken(UserCollectTokenEvent<?> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();

        new UserCompleteTaskEvent(user,
                QuestRequirement.COLLECT_ABILITY, token.getName(), 1L).callEvent();
        new UserCompleteTaskEvent(user,
                QuestRequirement.COLLECT_ABILITY, QuestRequirement.EMPTY_KEY, 1L).callEvent();

        log.debug("{} collected token {}", user.getId(), token.getName());

        active.remove(token);
        if (token instanceof Public publicToken) publicToken.remove();
    }

}
