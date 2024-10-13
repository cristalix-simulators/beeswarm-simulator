package dev.matswuuu.beeswarm.invoice.subscription;

import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import dev.matswuuu.beeswarm.event.user.passiveability.UserEquipPassiveAbilityEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
@Slf4j
public class UserBuySubscriptionListener {

    @GenericEventHandler
    public void onUserDonate(UserDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.SUBSCRIPTION) return;

        var user = event.getGamePlayer();
        var name = element.name();
        var subscription = new Subscription(name);

        user.getSubscriptions().put(name, subscription);
        user.getLimitedItemsPurchased().put(name, 1L);
        new UserEquipPassiveAbilityEvent<>(user, subscription).callEvent();
    }

}
