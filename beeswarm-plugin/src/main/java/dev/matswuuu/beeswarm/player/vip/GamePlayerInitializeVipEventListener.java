package dev.matswuuu.beeswarm.player.vip;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.tab.ITabService;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerInitializeVipEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    ITabService tabService;

    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        if (!gamePlayer.isVip()) return;

        var tabView = tabService.createConstantTabView();
        tabView.addPrefix(new VipTabPrefix());
        tabService.setTabView(gamePlayer.getId(), tabView);
        tabService.update(gamePlayer.getPlayer());
    }

}
