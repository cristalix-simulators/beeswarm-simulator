package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LargeShop extends AbstractShop {

    LargeShopScreen screen;
    List<PreviewShopItemElement> previewItems;

    public LargeShop(String name, List<PreviewShopItemElement> previewItems) {
        super(name);
        this.previewItems = previewItems;
        this.screen = new LargeShopScreen(this);
    }

    public PreviewShopItemElement getPreviewItem(String itemName) {
        return previewItems.stream()
                .filter(item -> item.getName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

    @Override
    public AbstractItemElement getItem(String itemName) {
        val previewItem = getPreviewItem(itemName);
        return previewItem == null ? null : previewItem.getFullShopItemElement();
    }

}
