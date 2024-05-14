package org.matswuuu.shop;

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
import org.matswuuu.event.shop.UserBuyShopItemEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.shopitem.ShopItem;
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

@GsonDeserializer(clazz = Shop.class, files = {"shop"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class ShopManager implements InitializableManager, JsonDeserializer<Shop> {

    Map<String, Shop> shops = new HashMap<>();
    GsonManager gsonManager;
    WorldManager worldManager;
    ItemManager itemManager;

    @Override
    public void initialize() {
        List<Shop> gsonList = gsonManager.getGsonList("shop/shop.json");
        for (val shop : gsonList) {
            val shopName = shop.name();
            val items = itemManager.getItems(ShopItem.class).stream()
                    .filter(i -> i.getShop().equals(shopName))
                    .collect(Collectors.toList());

            shop.items().addAll(itemManager.sortItems(items));
            shops.put(shopName, shop);
        }

        AdvancedModTransfer.registerUserChannel("bss:shop_buy", this::buy);
        AdvancedModTransfer.registerPlayerChannel("bss:request_preview", this::openPreview);
        AdvancedModTransfer.registerUserChannel("bss:request_item", this::open);
        AdvancedModTransfer.registerUserChannel("bss:request_upd_item", this::updateItem);
    }

    private Shop getShop(String name) {
        return shops.get(name);
    }

    private void preOpen(Shop shop, Player player) {
        new AdvancedModTransfer()
                .writeString(shop.name())
                .send("bss:shop_pre_open", player);
    }

    private void openPreview(Player player, AdvancedModTransfer data) {
        val name = data.readString();
        val shop = getShop(name);

        val outData = new AdvancedModTransfer().writeString(shop.name());

        for (val i : shop.items()) {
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
        val item = itemManager.getItem(index);

        new UserBuyShopItemEvent(user, (ShopItem) item).callEvent();
    }

    @Override
    public Shop deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val uuid = UUID.fromString(jsonObject.get("uuid").getAsString());

        val shop = new Shop(name, localizedName, new ArrayList<>());

        val npcModule = Wada.get().getFlexibleNPCManager();
        val npc = npcModule.npcBuilder()
                .skinFromUrl("https://pw.cristalix.gg/data/technical/kostyl_get_skin?uuid=" + uuid)
                .name("beeswarm.npc.seller.name")
                .location(worldManager.getLocation(name))
                .onPlayerRightClick(p -> preOpen(shop, p))
                .build();
        npcModule.addNpc(npc);

        return shop;
    }

}
