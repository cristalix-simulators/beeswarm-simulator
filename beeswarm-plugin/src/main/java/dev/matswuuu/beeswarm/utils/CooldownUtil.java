package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;

import java.util.concurrent.TimeUnit;

@UtilityClass
public class CooldownUtil {

    public void setOnCooldown(User user, String id, long cooldown, TimeUnit timeUnit) {
        user.getCooldownMap().put(id, System.currentTimeMillis() + timeUnit.toMillis(cooldown));
    }

    public void setOnCooldown(User user, String id, long cooldown) {
        setOnCooldown(user, id, cooldown, TimeUnit.MILLISECONDS);
    }

    public boolean isOnCooldown(User user, String id) {
        return user.getCooldownMap().getOrDefault(id, 0L) > System.currentTimeMillis();
    }

    public void execute(User user, String id, Runnable runnable,
                        long cooldown, TimeUnit timeUnit) {
        if (CooldownUtil.isOnCooldown(user, id)) return;

        runnable.run();
        setOnCooldown(user, id, cooldown, timeUnit);
    }

    public void execute(User user, String id, Runnable runnable, long cooldown) {
        execute(user, id, runnable, cooldown, TimeUnit.MILLISECONDS);
    }


}
