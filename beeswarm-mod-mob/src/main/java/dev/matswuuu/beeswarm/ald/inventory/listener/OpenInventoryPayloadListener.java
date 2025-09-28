package dev.matswuuu.beeswarm.ald.inventory.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.ald.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.ald.inventory.payload.OpenInventoryPayload;
import dev.matswuuu.beeswarm.ald.inventory.profile.PlayerProfileElement;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenInventoryPayloadListener implements PayloadListener<OpenInventoryPayload> {

    InventoryScreenManager inventoryMenu;

    @Override
    public Class<OpenInventoryPayload> getObjectType() {
        return OpenInventoryPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.INVENTORY_OPEN;
    }

    @Override
    public void onMessageReceived(OpenInventoryPayload payload) {
        val items = payload.getItems().stream()
                .filter(item -> !(item instanceof UndefinedItem))
                .collect(Collectors.toList());
        inventoryMenu.open(items);

        PlayerProfileElement.INSTANCE.updatePerks(payload.getVipUntil(), payload.getPerks());
        for (val item : payload.getEquipment()) {
            val equipableItem = (EquipableItem) item;
            val key = equipableItem.getPart().name();
            val name = equipableItem.getName();
            val itemStack = ItemBuilder.builder(Item.of(equipableItem.getItemId()))
                    .tagInfo("beeswarm", name)
                    .get();
            val localizedName = equipableItem.getLocalizedName();
            val characteristics = equipableItem.getCharacteristics();
            val description = equipableItem.getDescription();
            PlayerProfileElement.INSTANCE.updateSlot(
                    key, localizedName, characteristics, description, itemStack);
        }

        val amulets = payload.getAmulets();
        for (var i = 0; i < amulets.size(); i++) {
            val amulet = amulets.get(i);
            val key = String.valueOf(i);
            val itemStack = ItemBuilder.builder(Item.of(amulet.getItemId()))
                    .tagInfo("beeswarm", amulet.getName())
                    .get();
            val localizedName = amulet.getLocalizedName();
            val description = I18n.of(I18N.BEESWARM_ELEMENT_TOOLTIP_AMULET_TIME_RECEIVED,
                    TimeUtil.getMoscowTime(amulet.getReceivedTime()));

            val characteristics = amulet.getStats().values().stream()
                    .map(Stat::getI18n)
                    .collect(Collectors.toList());

            PlayerProfileElement.INSTANCE.updateSlot(
                    key, localizedName, Collections.singletonList(characteristics), description, itemStack);
        }
    }

}
