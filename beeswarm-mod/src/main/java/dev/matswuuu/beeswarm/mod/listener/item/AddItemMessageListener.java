package dev.matswuuu.beeswarm.mod.listener.item;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AddItemMessageListener implements MessageListener<InventoryItem> {

    @AutowiredBean
    ItemService itemService;

    @Override
    public Class<InventoryItem> getObjectType() {
        return InventoryItem.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.ITEM_ADD;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, InventoryItem object) {
        itemService.addItem(object);
    }

}
