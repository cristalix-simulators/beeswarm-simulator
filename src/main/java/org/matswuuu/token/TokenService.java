package org.matswuuu.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.hive.bee.ability.tokenlink.TokenLink;
import org.matswuuu.injection.Manager;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserService;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TokenService implements Listener {

    @Getter
    Map<AbstractToken, Pair<UUID, Location>> active = new HashMap<>();
    UserService userService;
    FieldService fieldService;

    public void add(AbstractToken token, UUID uuid, Location location) {
        active.put(token, new Pair<>(uuid, location));
    }

    public void collectAll(Player player) {
        for (var e : Map.copyOf(active).entrySet()) {
            var token = e.getKey();
            if (token instanceof TokenLink) continue;

            var pair = e.getValue();
            var ownerUuid = pair.getFirst();
            var loc = pair.getSecond();

            if ((ownerUuid != null) && ownerUuid.equals(player.getUniqueId())) {
                User user = player.getBungeePlayer();
                var fb = fieldService.getFlowerBlock(loc.getBlock());
                new UserCollectTokenEvent(user, token, fb).callEvent();
            }
        }
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        var user = event.getUser();
        var token = event.getToken();

        userService.complete(user, QuestRequirement.COLLECT_ABILITY,
                Map.of(token.getName(), 1L));

        log.info("{}({}) collected token {}",
                user.getPlayer().getName(), user.getId(), token.getName());

        active.remove(token);
        if (token instanceof PublicToken publicToken) publicToken.remove();
    }

}
