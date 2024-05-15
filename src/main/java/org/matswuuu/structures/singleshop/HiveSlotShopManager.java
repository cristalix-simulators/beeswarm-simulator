package org.matswuuu.structures.singleshop;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.shop.UserSingleShopBuyEvent;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.hive.SlotManager;
import org.matswuuu.shop.single.SingleShop;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class HiveSlotShopManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;
    SlotManager slotManager;

    @NonFinal
    long[] prices;
    @NonFinal
    SingleShop shop;

    @Override
    public void initialize() {
//        val json = GsonUtility.readJsonObject("structures/singleshop/hiveSlotShop.json");
//        prices = GsonUtility.getGson(json.get("prices"), long[].class);
//
//        val name = json.get("name").getAsString();
//        val pair = worldManager.getPointAndWorld(name);
//        val world = pair.getFirst();
//        val point = pair.getSecond();

//        shop = SingleShop.builder()
//                .world(world.worldName())
//                .loc(point.getV3())
//                .name(name)
//                .title(json.get("title").getAsString())
//                .description(json.get("description").getAsString())
//                .build();
//
//        structureManager.addStructure(shop);
    }

    @EventHandler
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
        createSlot(user, amount);
    }

    public void createSlot(User user, int index) {
        user.getBees().put(index, null);
        slotManager.getSlotData(user, index).send("bss:create_slot", user);
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
//        if (!(event.getStructure().equals(shop))) return;
//
//        val user = event.getUser();
//        val amount = user.getBees().size();
//        val index = amount - 25;
//        if (index >= prices.length) {
//            Utils.sendMessage(user, "beeswarm.singleshop.hiveslot.max");
//            return;
//        }

//        new AdvancedModTransfer()
//                .writeString(shop.getName())
//                .writeString(shop.getTitle())
//                .writeString(shop.getDescription())
//                .writeString(Utils.formatNumber(prices[index]))
//                .send("bss:singleshop_open", user);
    }

}
