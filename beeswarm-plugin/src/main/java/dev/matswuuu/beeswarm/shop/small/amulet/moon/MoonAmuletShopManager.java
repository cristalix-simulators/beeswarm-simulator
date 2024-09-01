package dev.matswuuu.beeswarm.shop.small.amulet.moon;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.small.UserPreOpenSmallShopEvent;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.small.amulet.AmuletShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class MoonAmuletShopManager implements Listener {

    ShopService shopService;

    @GenericEventHandler
    public void onUserPreOpenSmallShop(UserPreOpenSmallShopEvent<AmuletShop> event) {
        ModTransferManager.get().send(ModTransferChannel.AMULET_SHOP_PRE_OPEN,
                event.getGamePlayer(), event.getShop().getName()
        );
    }

    @MessageHandler(ModTransferChannel.AMULET_SHOP_REQUEST_LOAD)
    public void onUserRequestSmallShop(@Sender User user, String shopName) {
        var shop = shopService.getShop(shopName, AmuletShop.class);
        var itemData = shop.getItemData();
//        buffs.entrySet().stream()
//                .map(e -> I18n.of(I18N., e.getKey().getName(), Utils.formatNumber(e.getValue() * 100)))
//                .toList();
//        amulet-possible-buff
        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_PRE_OPEN, user,
                shopName,
                ItemUtil.getLocalizedName(itemData.getItemName()),
                itemData.getHoneyPrice(),
//                possibleBuffs,
                itemData.getItemPrice()
        );
    }

}
