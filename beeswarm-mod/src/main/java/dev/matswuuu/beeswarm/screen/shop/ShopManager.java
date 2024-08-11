package dev.matswuuu.beeswarm.screen.shop;

import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.LinkedHashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShopManager implements Manager {

    public static final String LOCALIZED_NAME_TEMPLATE = "beeswarm.item.%s.inventory-localized-name";

    Map<String, ShopItemElement> items = new LinkedHashMap<>();
    TopBarManager topBarManager;
    ItemManager itemManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:update-shop", this::updateState);
    }

    private void updateState(AdvancedByteBuf data) {
        while (data.isReadable()) {
            items.computeIfPresent(data.readString(), (k, v) ->
                    v.toBuilder()
                            .canPurchase(data.readBoolean())
                            .canEquip(data.readBoolean())
                            .build()
            );
        }
    }

    private boolean open(long price, Map<String, Integer> itemCost) {
        return topBarManager.getHoney() >= price && itemCost.entrySet().stream()
                .allMatch(e -> itemManager.getItem(e.getKey()).getAmount() >= e.getValue());
    }

}
