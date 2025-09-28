package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import dev.matswuuu.beeswarm.shop.ShopService;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.NBTUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.ArmorStand;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerInteractAtEntityHiveSlotShopEventListener
        implements BukkitEventListener<PlayerInteractAtEntityEvent> {

    ShopService shopService;
    ShopMenu shopMenu;

    @Override
    public void onEvent(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand armorStand)) return;

        var itemStack = armorStand.getEquipment().getHelmet();
        if (!NBTUtils.getString(itemStack, "beeswarm", "").equals("empty-hive-slot")) return;

        var user = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var shop = shopService.getShop("hive-slot-shop");
        shopMenu.open(user, shop);
    }

}
