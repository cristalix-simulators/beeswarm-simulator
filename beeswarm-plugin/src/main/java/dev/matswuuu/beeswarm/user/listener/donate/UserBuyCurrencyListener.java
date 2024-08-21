package dev.matswuuu.beeswarm.user.listener.donate;

import dev.matswuuu.beeswarm.event.user.invoice.UserDonateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
public class UserBuyCurrencyListener implements Listener {

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        var element = event.getElement();
        if (element.category() != TransactionCategory.GAME_CURRENCY) return;

        var user = event.getGamePlayer();
        user.setHoney(user.getHoney() + event.getAmount());
    }

}
