package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDonateHoneyEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    @Override
    public void onEvent(PlayerDonateEvent event) {
//        var element = event.getElement();
//        if (element.getCategory() != TransactionCategory.GAME_CURRENCY) return;
//
//        var user = event.getGamePlayer();
//        user.setHoney(user.getHoney() + event.getAmount());
    }

}
