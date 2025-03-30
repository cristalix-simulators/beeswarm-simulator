package dev.matswuuu.beeswarm.mod.screen.slot.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeFeedModal;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.HorizontalLayout;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeFeedMessageListener implements MessageListener<AdvancedByteBuf> {

    BeeService beeService;
    ItemService itemService;
    DynamicElementService dynamicElementService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.HIVE_SLOT_FEED_BEE_MODAL_LOAD;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val bee = beeService.getBee(object.readInt());
        val itemName = object.readString();
        val treatBond = object.readInt();
        val giftedRequired = object.readLong();
        val total = itemService.getItem(itemName).getAmount();

        val modal = dynamicElementService.<BeeFeedModal>getLoadingElement(BeeFeedModal.ID);
        modal.load(bee, itemName, treatBond, giftedRequired, total);
    }

}
