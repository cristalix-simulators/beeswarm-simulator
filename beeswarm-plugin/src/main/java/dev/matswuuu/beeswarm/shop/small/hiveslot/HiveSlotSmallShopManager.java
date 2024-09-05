package dev.matswuuu.beeswarm.shop.small.hiveslot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveSlotSmallShopManager {

    UserRepository userRepository;
    SlotManager slotManager;

    @GenericEventHandler
    public void onUserBuySingleItem(UserBuyShopItemEvent<HiveSlotSmallShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var bees = user.getBees();
        var amount = bees.size();
        var index = amount - 25;
        if (index == 25) return;

        var price = event.getShop().getPrices()[index];
        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        slotManager.createNewSlot(user, amount);
    }

}
