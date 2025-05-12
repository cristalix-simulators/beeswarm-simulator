package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
public class PlayerDonatePerkEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    @Override
    public void onEvent(PlayerDonateEvent event) {
//        var element = event.getElement();
//        if (element.getCategory() != TransactionCategory.SUBSCRIPTION) return;
//
//        var user = event.getGamePlayer();
//        var name = element.getName();
//        var subscription = new Subscription(name);
//
//        user.getSubscriptions().put(name, subscription);
//        user.getLimitedItemsPurchased().put(name, 1L);
//        new UserEquipPassiveAbilityEvent<>(user, subscription).callEvent();
    }

}
