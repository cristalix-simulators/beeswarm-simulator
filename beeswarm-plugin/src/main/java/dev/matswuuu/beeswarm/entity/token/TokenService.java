package dev.matswuuu.beeswarm.entity.token;

import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.hive.bee.ability.tokenlink.TokenLink;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TokenService {

    @Getter
    Map<AbstractToken, UUID> active = new HashMap<>();
    FieldService fieldService;

    @GenericEventHandler
    public void onTokenSpawn(TokenSpawnEvent<?> event) {
        active.put(event.getToken(), null);
    }

    @GenericEventHandler
    public void onUserTokenSpawn(UserTokenSpawnEvent<?> event) {
        active.put(event.getToken(), event.getGamePlayer().getId());
    }

    public void removeToken(AbstractToken token) {
        active.remove(token);
        if (token instanceof Public publicToken) publicToken.remove();
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractToken> Collection<T> getTokens(Class<T> type) {
        return (Collection<T>) active.keySet().stream()
                .filter(type::isInstance)
                .toList();
    }

    public void collectAll(Player player) {
        for (var e : new HashMap<>(active).entrySet()) {
            var token = e.getKey();
            if (token instanceof TokenLink) continue;

            var ownerUuid = e.getValue();
            if ((ownerUuid != null) && ownerUuid.equals(player.getUniqueId())) {
                var fb = fieldService.getFlowerBlock(token.getLocation());
                new UserCollectTokenEvent<>(UserUtil.getUser(player), token, fb).callEvent();
            }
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
