package dev.matswuuu.beeswarm.donate.listener;

import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.wada.event.PlayerDonateEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerDonateItemEventListener
        implements BukkitEventListener<PlayerDonateEvent> {

    UserRepository userRepository;

    @Override
    public void onEvent(PlayerDonateEvent event) {
//        var element = event.getElement();
//        var category = element.getCategory();
//        if (category != TransactionCategory.GAME_ITEM &&
//                category != TransactionCategory.BOOSTER) return;
//
//        userRepository.changeItemAmount(event.getGamePlayer(),
//                element.getName(), event.getAmount());
    }

}
