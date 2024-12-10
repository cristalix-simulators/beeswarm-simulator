package dev.matswuuu.beeswarm.user.listener.donate;

import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
public class UserBuyCurrencyListener {

    @GenericEventHandler
    public void onUserDonate(GamePlayerDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.GAME_CURRENCY) return;

        var user = event.getGamePlayer();
        user.setHoney(user.getHoney() + event.getAmount());
    }

}
