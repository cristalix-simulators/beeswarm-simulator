package dev.matswuuu.beeswarm.shop.small.vending.hiveslot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuySingleItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserLoadSingleShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.single.UserUpdateSingleShopEvent;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.shop.single.SingleShopManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveSlotVendingShopManager implements Listener {

    UserRepository userRepository;
    SlotManager slotManager;

    @GenericEventHandler
    public void onUserBuySingleItem(UserBuyShopItemEvent<HiveSlotVendingShop> event) {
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
