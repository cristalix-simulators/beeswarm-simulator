package dev.matswuuu.beeswarm.item.inventory.listener;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.item.inventory.InventoryMenu;
import dev.matswuuu.beeswarm.item.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.item.inventory.payload.OpenInventoryPayload;
import dev.matswuuu.beeswarm.data.item.UndefinedItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.Collections;
import java.util.List;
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
        val menu = inventoryMenu.getInventoryMenu();
        if (!(Enginex.getCurrentScreen() instanceof InventoryMenu)) {
            val items = payload.getItems().stream()
                    .filter(item -> !(item instanceof UndefinedItem))
                    .collect(Collectors.toList());
            menu.open(items);
        }

        val profileElement = menu.getProfileElement();

        profileElement.updatePerks(payload.getVipUntil(), payload.getPerks());
        for (val item : payload.getEquipment()) {
            val equipableItem = (EquipableItem) item;
            val key = equipableItem.getPart().name();
            val texture = equipableItem.getTexture();
            val localizedName = equipableItem.getLocalizedName();
            val characteristics = equipableItem.getCharacteristics();
            val description = equipableItem.getDescription();
            profileElement.updateSlot(
                    key, localizedName, characteristics, description, texture);
        }

        val amulets = payload.getAmulets();
        for (var i = 0; i < amulets.size(); i++) {
            val amulet = amulets.get(i);
            val key = String.valueOf(i);
            val texture = amulet.getName();
            val localizedName = amulet.getLocalizedName();
            val description = I18n.of(I18N.BEESWARM_ELEMENT_TOOLTIP_AMULET_TIME_RECEIVED,
                    TimeUtil.getMoscowTime(amulet.getReceivedTime()));

            val characteristics = amulet.getStats().values().stream()
                    .map(Stat::getI18n)
                    .collect(Collectors.toList());

            profileElement.updateSlot(
                    key, localizedName, Collections.singletonList(characteristics), description, texture);
        }
    }

}
