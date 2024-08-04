package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemAmountChangeListener implements Listener {

    UserRepository userRepository;

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onItemAmountChange(ItemAmountChangeEvent<?> event) {
        var amount = event.getAmount();
        if (amount == 0) return;
        userRepository.changeItemAmount(event.getGamePlayer(), event.getItem(), amount);
    }

}
