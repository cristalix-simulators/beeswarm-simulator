package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
public class PlayerUtil {

    public boolean validateVip(User gamePlayer) {
        if (gamePlayer.getVipUntil() >= System.currentTimeMillis()) return true;
        log.error("{} is not VIP!", gamePlayer.getId());
        return false;
    }

}
