package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserPreOpenShopEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.shop.ShopManager;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.large.LargeShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.util.Vector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class VendingShopManager implements ShopManager<AbstractVendingShop<?>>, Listener {

    GameWorldService gameWorldService;
    ShopService shopService;

    @Override
    public void setupShop(AbstractVendingShop<?> shop) {
        var shopName = shop.getName();
        var location = gameWorldService.getUniquePointLocation(shopName).add(0.5, 4.5, 0.5);
        var tag = gameWorldService.getUniquePoint(shopName).getTag().split(" ");

        var structureManager = Wada.get().getInteractiveStructureManager();
        var structure = structureManager.structureBuilder()
                .color(Color.LIGHT_YELLOW.alpha(0.15))
                .location(location)
                .size(new Vector(Double.parseDouble(tag[0]), Double.parseDouble(tag[1]), Double.parseDouble(tag[2])))
                .rotationY(Float.parseFloat(tag[3]))
                .hint(I18N.BEESWARM_SHOP_SMALL_VENDING_OPEN)
                .hintOffset(new Vector(0, 8, 0))
                .onInteract(player ->
                        new UserPreOpenShopEvent<>(UserUtil.getUser(player), shop).callEvent()
                )
                .build();
        structureManager.addStructure(structure);
    }

    @GenericEventHandler
    public void onUserPreOpenShop(UserPreOpenShopEvent<AbstractVendingShop<?>> event) {
        var user = event.getGamePlayer();
        var shop = event.getShop();

        if (ObjectUtils.countNotNull(user.getBees()) >= shop.getBeesRequired()) {
            ModTransferManager.get().send(
                    ModTransferChannel.SMALL_SHOP_PRE_OPEN, user, shop.getName());
        }
    }

    @GenericEventHandler(priority = EventPriority.HIGHEST)
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<AbstractVendingShop<?>> event) {
        if (event.isDataSet()) return;

        var itemData = event.getShop().getItemData();
        event.setHoneyPrice(itemData.getHoneyPrice())
                .setItemPrice(itemData.getItemPrice());
    }

}
