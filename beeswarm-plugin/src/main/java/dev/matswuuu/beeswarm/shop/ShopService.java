package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.single.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@SuppressWarnings({"unchecked", "rawtypes"})
public class ShopService {

    Map<String, AbstractShop> shops;
    Set<ShopManager> shopManagers;

    @PostConstruct
    public void init() {
        for (var manager : shopManagers) {
            var shopClass = ResolvableType.forInstance(manager)
                    .getGeneric(0)
                    .toClass();

            for (var shop : shops.values())
                if (shop.getClass().equals(shopClass)) manager.setupShop(shop);
        }
    }

    public <T extends AbstractShop> T getShop(String shopName, Class<T> shopClass) {
        return (T) shops.get(shopName);
    }

    public AbstractShop getShop(String shopName) {
        return getShop(shopName, AbstractShop.class);
    }

    @MessageHandler(ModTransferChannel.SHOP_BUY)
    public void onUserBuyItem(@Sender User user, String shopName,
                              String itemName, AdvancedByteBuf data) {
        var amount = data.isReadable() ? data.readInt() : 1;
        new UserBuyShopItemEvent<>(user, getShop(shopName), itemName, amount).callEvent();
    }

}
