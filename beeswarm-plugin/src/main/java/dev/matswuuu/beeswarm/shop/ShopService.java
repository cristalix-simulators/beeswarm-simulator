package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import ru.cristalix.core.statistic.MongoPlayerStatisticService;

import java.util.Collection;
import java.util.Map;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Autowired, @Lazy})
public class ShopService {

    Map<String, AbstractShop> shops;

    @SuppressWarnings("unchecked")
    public <T extends AbstractShop> T getShop(String shopName, Class<T> shopClass) {
        return (T) shops.get(shopName);
    }

    public AbstractShop getShop(String shopName) {
        return getShop(shopName, AbstractShop.class);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractShop> Collection<T> getShops(Class<T> shopClass) {
        return (Collection<T>) shops.values().stream()
                .filter(shopClass::isInstance)
                .toList();
    }

    @MessageHandler(ModTransferChannel.SHOP_BUY)
    public void onUserBuyItem(@Sender User user, String shopName,
                              String itemName, AdvancedByteBuf data) {
        var amount = data.isReadable() ? data.readInt() : 1;
        new UserBuyShopItemEvent<>(user, getShop(shopName), itemName, amount).callEvent();
    }

}
