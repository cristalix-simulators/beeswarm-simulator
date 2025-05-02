package dev.matswuuu.beeswarm.user.listener.donate;

import dev.matswuuu.beeswarm.event.user.invoice.GamePlayerDonateEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.TransactionCategory;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserBuyItemListener {

    UserRepository userRepository;

    @GenericEventHandler
    public void onUserDonate(GamePlayerDonateEvent event) {
        var element = event.getElement();
        var category = element.getCategory();
        if (category != TransactionCategory.GAME_ITEM &&
                category != TransactionCategory.BOOSTER) return;

        userRepository.changeItemAmount(event.getGamePlayer(),
                element.getName(), event.getAmount());

    }

}
