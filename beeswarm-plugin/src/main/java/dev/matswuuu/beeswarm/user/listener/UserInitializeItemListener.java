package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.mod.ModLoadedEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeItemListener {

    @Order(Ordered.HIGHEST_PRECEDENCE)
    @EventListener
    public void onGamePlayerInitialize(ModLoadedEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var items = gamePlayer.getItems();
        ModTransferManager.get().send(ModTransferChannel.ITEMS_ADD, gamePlayer, items.values());
    }

}
