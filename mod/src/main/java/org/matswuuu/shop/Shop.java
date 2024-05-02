package org.matswuuu.shop;

import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.nbt.NBTBase;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class Shop extends GuiScreen {

    final List<AbstractElement> itemRenders = new ArrayList<>();
    final AbstractElement itemLayout = new HorizontalLayout(150)
                .setSize(new V3(1000, 1000))
            .setOriginAndAlign(Relative.CENTER);

    int currentItemIndex;

    public Shop() {
        for (int i = 0; i < 10; i++) {
            createPreviewItem("123", i % 2 == 0 ? 1 : 3, i);
        }

        itemLayout.onMouseWheel(this::scroll);

        for (int i = 0; i < 5; i++)
            itemLayout.addChild(itemRenders.get(i));

        updatePreviewItems();

        addChild(itemLayout);
    }

    private void createPreviewItem(String name, int i, int test) {
        val nbtMap = new HashMap<String, NBTBase>();
        nbtMap.put("beeswarm", NBTTagString.of(name));

        val nbt = NBTTagCompound.of(nbtMap);
        val texture = ItemStack.of(Item.of(i), 1, 0);
//        texture.setTagCompound(nbt);

        val itemRender = new ItemRender(texture)
                .setScale(new V3(3, 3))
                .setSize(new V3(100, 100))
                .setOriginAndAlign(Relative.CENTER);

        val itemNameText = new Text(String.valueOf(test))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);

        val carvedContainer = new CarvedRectangle(5, 2)
                .setColor(Palette.GREY_DARK.alpha(0.2))
                .setSize(new V3(300, 400))
                .addChild(itemRender, itemNameText);

        itemRenders.add(carvedContainer);
    }

    private void scroll(AbstractElement e, int i) {
        val lastIndex = itemRenders.size() - 1;

        if (i > 0)
            currentItemIndex = currentItemIndex == lastIndex ? 0 : currentItemIndex + 1;
        else
            currentItemIndex = currentItemIndex == 0 ? lastIndex : currentItemIndex - 1;

        updatePreviewItems();
    }

    private void updatePreviewItems() {
        itemLayout.clearChilds();
        val lastIndex = itemRenders.size() - 1;
        int limit = 5;

        if (currentItemIndex == 0)
            for (int i = 0; i < limit; i++)
                itemLayout.addChild(itemRenders.get(i));
        else if (currentItemIndex == lastIndex)
            for (int i = lastIndex; i == lastIndex - limit ; i--) {

            }
        else
            for (int i = currentItemIndex - 2; i < currentItemIndex + 2; i++)
                itemLayout.addChild(itemRenders.get(i));
    }

}
