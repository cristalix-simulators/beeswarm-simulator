package dev.matswuuu.beeswarm.mod.listener.item;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AddItemsMessageListener implements MessageListener<AbstractItem> {

    ItemService itemService;

    @Override
    public Class<AbstractItem> getObjectType() {
        return AbstractItem.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.ITEMS_ADD;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<AbstractItem> object) {
        for (val item : object) {
            itemService.addItem(item);
        }
    }

}
