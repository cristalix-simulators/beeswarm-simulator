package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HiveSlotShopManager implements SingleShopManager, Listener {

    SlotManager slotManager;
    long[] prices;

    @Inject
    public HiveSlotShopManager(SlotManager slotManager) {
        this.slotManager = slotManager;

        val json = GsonUtility.readJsonObject("hive/hiveSlots.json");
        prices = GsonUtility.getGson(json.get("prices"), long[].class);
    }

    @EventHandler
    @Override
    public void onUserSingleShopBuy(UserSingleShopBuyEvent event) {
        val user = event.getUser();
        val bees = user.getBees();
        val amount = bees.size();

        val price = prices[amount - 25];
        if (user.getHoney() < price) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        user.changeHoneyAmount(-price);
        bees.put(amount, null);
        slotManager.getSlotData(user, amount).send("bss:create_slot", user);
    }

    @EventHandler
    @Override
    public void onUserPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof SingleShop shop)) return;

        val user = event.getUser();
        val amount = user.getBees().size();
        val index = amount - 25;
        if (index >= prices.length) {
            Utils.sendMessage(user, "beeswarm.singleshop.hiveslot.max");
            return;
        }

        new UserModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getTitle())
                .writeString(shop.getDescription())
                .writeString(shop.getImageUrl())
                .writeString(Utils.formatNumber(prices[index]))
                .send("bss:singleshop_open", user);
    }

}
