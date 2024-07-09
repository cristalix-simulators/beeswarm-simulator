package org.matswuuu.token;

import dev.matswuuu.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Scheduler(period = 1)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class TokenIntersectionTask implements Runnable {

    UserDataService userDataService;
    FieldService fieldService;
    TokenService tokenService;

    @Override
    public void run() {
        var active = tokenService.getActive();
        for (var e : Map.copyOf(active).entrySet()) {
            var token = e.getKey();
            var pair = e.getValue();
            var ownerUuid = pair.getFirst();
            var loc = pair.getSecond();
            var user = userDataService.getOnlineUsers().stream()
                    .filter(u -> {
                        var p = u.getPlayer();
                        return p.getWorld().equals(loc.getWorld()) &&
                                (p.getLocation().distanceSquared(loc) <= 3);
                    })
                    .findFirst()
                    .orElse(null);

            if (user != null) {
                if ((ownerUuid != null) && !ownerUuid.equals(user.getId())) continue;

                var fb = fieldService.getFlowerBlock(loc.getBlock());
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

}
