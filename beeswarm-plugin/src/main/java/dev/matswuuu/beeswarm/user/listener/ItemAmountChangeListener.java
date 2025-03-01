package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemAmountChangeListener {

    BeeSwarmGamePlayerService playerService;

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onItemAmountChange(ItemAmountChangeEvent<?> event) {
        var amount = event.getAmount();
        if (amount != 0) {
            playerService.addItem(event.getGamePlayer(), event.getItem(), amount);
        }
    }

}
