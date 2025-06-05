package dev.matswuuu.beeswarm.player.vip.listener;

import dev.matswuuu.beeswarm.player.vip.VipService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeVipEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    VipService vipService;

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        if (!gamePlayer.isVip()) vipService.initVip(gamePlayer);
    }

}
