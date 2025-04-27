package dev.matswuuu.beeswarm.mod.listener.equipment;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.data.item.equipment.EquipmentItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.profile.PlayerProfileElement;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ItemEquipmentUpdateMessageListener implements MessageListener<String> {

    ItemService itemService;

    @Override
    public Class<String> getObjectType() {
        return String.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.ITEM_EQUIPMENT_UPDATE;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context, Collection<String> object) {
        for (val itemName : object) {
            val item = (EquipmentItem) itemService.getItem(itemName);
            PlayerProfileElement.INSTANCE.updateSlot(item);
        }
    }

}
