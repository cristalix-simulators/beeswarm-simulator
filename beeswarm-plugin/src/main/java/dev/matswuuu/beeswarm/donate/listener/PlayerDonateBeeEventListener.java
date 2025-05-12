package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import org.springframework.stereotype.Component;

@Component
public class PlayerDonateBeeEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    @Override
    public void onEvent(PlayerDonateEvent event) {
//        var element = event.getElement();
//        if (element.getCategory() != TransactionCategory.PET) return;
//
//        var user = event.getGamePlayer();
//        var name = element.getName();
//
//        var limitedItemsPurchased = user.getLimitedItemsPurchased();
//        if (limitedItemsPurchased.containsKey(name)) {
//            MessageUtil.sendMessage(user, "beeswarm.shop.limit");
//            return;
//        }
//
//        limitedItemsPurchased.put(name, 1L);
//        userRepository.changeItemAmount(user, "certain-egg-" + name, 1);
    }

}
