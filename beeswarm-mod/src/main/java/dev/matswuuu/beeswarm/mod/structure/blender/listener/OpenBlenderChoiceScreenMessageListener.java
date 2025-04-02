package dev.matswuuu.beeswarm.mod.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.structure.blender.element.BlenderSelectionScreen;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.mod.structure.blender.data.CraftingItemData;
import dev.matswuuu.beeswarm.mod.utils.ItemUtil;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenBlenderChoiceScreenMessageListener
        implements MessageListener<AdvancedByteBuf> {

    ItemService itemService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.BLENDER_OPEN_CHOICE_SCREEN;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, AdvancedByteBuf object) {
        val structureName = object.readString();
        val craftingItems = (List<CraftingItemData>) context.readCollection(object, CraftingItemData.class);
        val items = itemService.getItemMap();

        for (val item : craftingItems) {
            val total = ItemUtil.getTotal(items, item.getIngredients());
            item.setTotal(total);
        }

        new BlenderSelectionScreen(structureName, craftingItems).open();
    }

}
