package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.shop.PlayerSingleShopBuyEvent;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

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
    public void onPlayerSingleShopBuy(PlayerSingleShopBuyEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val bees = user.getBees();
        val amount = bees.size();

        val price = prices[amount - 25];
        if (user.getHoney() < price) {
            Anime.killboardMessage(player, "beeswarm.shop.notenoughhoney");
            return;
        }

        user.changeHoneyAmount(-price);
        bees.put(amount, null);
        slotManager.getSlotData(player, amount).send("bss:create_slot", player);
    }

    @EventHandler
    @Override
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        if (!(event.getStructure() instanceof SingleShop shop)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();
        val amount = user.getBees().size();
        val index = amount - 25;
        if (index >= prices.length) {
            Anime.killboardMessage(player, "beeswarm.singleshop.hiveslot.max");
            return;
        }

        new ModTransfer()
                .writeString(shop.getName())
                .writeString(shop.getTitle())
                .writeString(shop.getDescription())
                .writeString(shop.getImageUrl())
                .writeString(Utils.formatNumber(prices[index]))
                .send("bss:singleshop_open", player);
    }

}
