package org.matswuuu.shop.base;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.event.shop.UserBuyShopItemEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.wada.Wada;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@GsonDeserializer(clazz = BaseShop.class, files = {"shop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BaseShopManager implements InitializableManager, JsonDeserializer<BaseShop> {

    Map<String, BaseShop> shops = new HashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    WorldManager worldManager;
    ItemManager itemManager;
    BeeManager beeManager;

    @Override
    public void initialize() {
        List<BaseShop> gsonList = gsonManager.getGsonList("shop/shop.json");
        for (val shop : gsonList) {
            val shopName = shop.getName();
            val items = itemManager.getItems(ShopItem.class).stream()
                    .filter(i -> i.getShop().equals(shopName))
                    .collect(Collectors.toList());

            shop.getItems().addAll(itemManager.sortItems(items));
            shops.put(shopName, shop);
        }

        AdvancedModTransfer.registerUserChannel("bss:shop_buy", this::buy);
        AdvancedModTransfer.registerPlayerChannel("bss:request_preview", this::openPreview);
        AdvancedModTransfer.registerUserChannel("bss:request_item", this::open);
        AdvancedModTransfer.registerUserChannel("bss:request_upd_item", this::updateItem);
    }

    private void preOpen(BaseShop shop, Player player) {
        User user = player.getBungeePlayer();
        if (beeManager.countBees(user) < shop.getBeesRequired()) return;

        new AdvancedModTransfer()
                .writeString(shop.getName())
                .send("bss:shop_pre_open", player);
    }

    private void openPreview(Player player, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = shops.get(name);

        val outData = new AdvancedModTransfer().writeString(shop.getName());

        for (val i : shop.getItems()) {
            val abstractItem = (AbstractItem) i;
            outData.writeInt(itemManager.getIndex(abstractItem))
                    .writeString(abstractItem.getLocalizedName())
                    .writeLong(i.getPrice())
                    .writeItem(i.getItemStack());
        }

        outData.send("bss:shop_preview_open", player);
    }

    private void open(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val item = (AbstractShopItem) itemManager.getItem(itemIndex);
        val purchased = user.getItems().containsKey(item);

        val outData = new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeString(item.getDescription())
                .writeBoolean(purchased);

        for (val e : item.getShopCost().entrySet())
            outData.writeString(e.getKey())
                    .writeInt(e.getValue());

        outData.send("bss:shop_open_item", user);
    }

    private void updateItem(User user, AdvancedModTransfer data) {
        val name = data.readString();
        val itemIndex = data.readInt();
        val childIndex = data.readInt();

        val item = itemManager.getItem(itemIndex);
        val purchased = user.getItems().containsKey(item);

        new AdvancedModTransfer()
                .writeString(name)
                .writeInt(childIndex)
                .writeBoolean(purchased)
                .send("bss:shop_update_item", user);
    }

    public void buy(User user, AdvancedModTransfer data) {
        val index = data.readInt();
        val shopItem = (AbstractShopItem) itemManager.getItem(index);
        val price = shopItem.getPrice();
        val shopCost = shopItem.getShopCost();
        val items = user.getItems();

        if (items.containsKey(shopItem)) {
            new UserEquipShopItemEvent(user, shopItem).callEvent();

            Utils.sendMessage(user, "beeswarm.shop.playerquipeditem");
            return;
        }

        if (user.getHoney() < price) {
            Utils.sendMessage(user, "beeswarm.shop.notenoughhoney");
            return;
        }

        for (val entry : shopCost.entrySet()) {
            val item = itemManager.getItem(entry.getKey());
            val amount = entry.getValue();

            if (!items.containsKey(item) || (items.get(item) < amount)) {
                Utils.sendMessage(user, "beeswarm.singleshop.notenoughitems");
                return;
            }
        }

        Utils.sendMessage(user, "beeswarm.singleshop.success");

        user.setHoney(user.getHoney() - price);
        for (val e : shopCost.entrySet())
            userRepository.changeItemAmount(user, itemManager.getItem(e.getKey()), e.getValue());

        user.getItems().put(shopItem, 1);

        new UserEquipShopItemEvent(user, shopItem).callEvent();
    }

    @Override
    public BaseShop deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val uuid = UUID.fromString(jsonObject.get("uuid").getAsString());
        val location = worldManager.getLocation(name);
        val beesRequired = worldManager.getWorldData(location.getWorld()).beesRequired();

        val shop = new BaseShop(name, localizedName, beesRequired);

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .skinFromUrl("https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=" + uuid)
                .name("beeswarm.npc.seller.name")
                .location(location)
                .onPlayerRightClick(p -> preOpen(shop, p))
                .build();
        npcModule.addNpc(npc);

        return shop;
    }

}
