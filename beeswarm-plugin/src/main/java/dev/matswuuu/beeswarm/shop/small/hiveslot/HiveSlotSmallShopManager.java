package dev.matswuuu.beeswarm.shop.small.hiveslot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.ObjectUtils;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HiveSlotSmallShopManager {

    UserRepository userRepository;
    ShopService shopService;
    SlotManager slotManager;

    @GenericEventHandler
    public void onPlayerArmorStandManipulate(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand armorStand)) return;

        var nmsItem = CraftItemStack.asNMSCopy(armorStand.getEquipment().getHelmet());
        var nbtTagCompound = nmsItem.getTag();
        if (nbtTagCompound == null ||
                !nbtTagCompound.hasKey("beeswarm") ||
                !nbtTagCompound.getString("beeswarm").equals("empty-hive-slot")) return;

        var user = UserUtil.getUser(event.getPlayer());
        var shop = shopService.getShop("hive-slot-shop");

        if (ObjectUtils.countNotNull(user.getBees()) >= shop.getBeesRequired()) {
            ModTransferManager.get().send(
                    ModTransferChannel.SMALL_SHOP_PRE_OPEN, user, shop.getName());
        }
    }

    private long getPrice(User user, HiveSlotSmallShop shop) {
        var index = user.getBees().size() - 25;
        return index == 25 ? -1 : shop.getPrices()[index];
    }

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<HiveSlotSmallShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var shop = event.getShop();
        var itemData = (SmallShopItemData) shop.getItemData();
        var itemName = itemData.getItemName();

        ModTransferManager.get().send(ModTransferChannel.SMALL_SHOP_LOAD, user,
                shop.getName(),
                itemName,
                ItemUtil.getInventoryLocalizedName(itemName),
                getPrice(user, shop),
                Map.of(),
                user.getLimitedItemsPurchased()
                        .getOrDefault(itemName, 0L) == itemData.getLimit(),
                List.of(1L),
                1L,
                false
        );
    }

    @GenericEventHandler
    public void onUserRequestShopItemUpdate(UserRequestShopItemUpdateEvent<HiveSlotSmallShop> event) {
        event.setHoneyPrice(getPrice(event.getGamePlayer(), event.getShop()));
    }

    @GenericEventHandler
    public void onUserBuyShopItem(UserBuyShopItemEvent<HiveSlotSmallShop> event) {
        event.setCancelled(true);

        var user = event.getGamePlayer();
        var price = getPrice(user, event.getShop());
        if (price == -1) return;

        user.getLimitedItemsPurchased().merge(event.getItemName(), 1L, Long::sum);
        if (user.getHoney() < price) {
            MessageUtil.sendMessage(user, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        userRepository.changeHoneyAmount(user, -price);
        slotManager.createNewSlot(user, user.getBees().size());
    }

}
