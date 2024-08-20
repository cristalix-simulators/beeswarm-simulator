package dev.matswuuu.beeswarm.token;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Scheduler
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TokenIntersectionTask implements Runnable {

    GamePlayerService gamePlayerService;
    FieldService fieldService;
    TokenService tokenService;

    @Override
    public void run() {
        var active = tokenService.getActive();
        for (var e : new HashMap<>(active).entrySet()) {
            var token = e.getKey();
            var location = token.getLocation();
            var ownerUuid = e.getValue();

            var intersected = token.getIntersected();
            var user = gamePlayerService.getOnlineGamePlayers(User.class).stream()
                    .filter(u -> {
                        var p = u.getPlayer();
                        var canCollect = p.getWorld().equals(location.getWorld()) &&
                                p.getLocation().distanceSquared(location) <= 3;
                        if (!canCollect) intersected.remove(u.getId());
                        return canCollect;
                    })
                    .findFirst()
                    .orElse(null);

            if (user != null) {
                var uuid = user.getId();
                if (ownerUuid == null || ownerUuid.equals(uuid)) {
                    var fb = fieldService.getFlowerBlock(location.getBlock());
                    if (!intersected.contains(uuid)) {
                        intersected.add(uuid);
                        new UserCollectTokenEvent<>(user, token, fb).callEvent();
                    }
                }
            }

            if (token.getTimeCreated() > System.currentTimeMillis() - token.getExpireAfter()) {
                if (token instanceof PublicToken publicToken) publicToken.rotate();
            } else {
                active.remove(token);
                if (token instanceof PublicToken publicToken) publicToken.remove();
            }
        }
    }

}
