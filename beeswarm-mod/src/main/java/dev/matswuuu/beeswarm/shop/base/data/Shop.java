package dev.matswuuu.beeswarm.shop.base.data;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.shop.base.ItemScreen;
import dev.matswuuu.sprukkit.shop.base.PreviewItemScreen;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Shop {

    List<PreviewShopItem> items = new ArrayList<>();
    String name;

    public void addPreviewItem(int index, String localizedName, long price, ItemStack itemStack) {
        items.add(new PreviewShopItem(index, localizedName, price, itemStack));
    }

    public ShopItem addItem(int childIndex, String description, Map<String, Integer> cost, boolean purchased) {
        val previewItem = items.remove(childIndex);
        val item = new ShopItem(previewItem, description, cost);
        item.setPurchased(purchased);

        items.add(childIndex, item);

        return item;
    }

    public void openPreviewScreen() {
        new PreviewItemScreen(this).open();
    }

    public void preOpenItemScreen(int index) {
        val item = items.get(index);
        if (item instanceof ShopItem)
            new ModTransfer()
                    .writeString(name)
                    .writeInt(item.getIndex())
                    .writeInt(index)
                    .send("bss:request_upd_item");
        else
            new ModTransfer()
                    .writeString(name)
                    .writeInt(item.getIndex())
                    .writeInt(index)
                    .send("bss:request_item");
    }

    public void openItemScreen(ShopItem item) {
        new ItemScreen(name, item).open();
    }

}
