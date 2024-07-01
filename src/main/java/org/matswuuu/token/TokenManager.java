package org.matswuuu.token;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.hive.bee.ability.tokenlink.TokenLink;
import org.matswuuu.injection.Manager;
import org.matswuuu.quest.data.QuestRequirement;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RepeatingTask(period = 1)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class TokenManager extends BukkitRunnable implements Manager {

    Map<AbstractToken, Pair<UUID, Location>> active = new HashMap<>();
    UserDataService userDataService;
    UserService userService;
    FieldService fieldService;

    public void add(AbstractToken token, UUID uuid, Location location) {
        active.put(token, new Pair<>(uuid, location));
    }

    @Override
    public void run() {
        for (val e : Map.copyOf(active).entrySet()) {
            val token = e.getKey();
            val pair = e.getValue();
            val ownerUuid = pair.getFirst();
            val loc = pair.getSecond();
            val user = userDataService.getOnlineUsers().stream()
                    .filter(u -> {
                        var p = u.getPlayer();
                        return p.getWorld().equals(loc.getWorld()) &&
                                (p.getLocation().distanceSquared(loc) <= 3);
                    })
                    .findFirst()
                    .orElse(null);

            if (user != null) {
                if ((ownerUuid != null) && !ownerUuid.equals(user.getId())) continue;

                val fb = fieldService.getFlowerBlock(loc.getBlock());
                new UserCollectTokenEvent(user, token, fb).callEvent();
            }

            if (token.getTimeCreated() > System.currentTimeMillis() - token.getExpireAfter()) {
                if (token instanceof PublicToken publicToken) publicToken.rotate();
            } else {
                active.remove(token);
                if (token instanceof PublicToken publicToken) publicToken.remove();
            }
        }
    }

    public void collectAll(Player player) {
        for (val e : Map.copyOf(active).entrySet()) {
            val token = e.getKey();
            if (token instanceof TokenLink) continue;

            val pair = e.getValue();
            val ownerUuid = pair.getFirst();
            val loc = pair.getSecond();

            if ((ownerUuid != null) && ownerUuid.equals(player.getUniqueId())) {
                User user = player.getBungeePlayer();
                val fb = fieldService.getFlowerBlock(loc.getBlock());
                new UserCollectTokenEvent(user, token, fb).callEvent();
            }
        }
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        val user = event.getUser();
        val token = event.getToken();

        userService.complete(user, QuestRequirement.COLLECT_ABILITY,
                Map.of(token.getName(), 1L));

        log.info("{}({}) collected token {}",
                user.getPlayer().getName(), user.getId(), token.getName());

        active.remove(token);
        if (token instanceof PublicToken publicToken) publicToken.remove();
    }

}
