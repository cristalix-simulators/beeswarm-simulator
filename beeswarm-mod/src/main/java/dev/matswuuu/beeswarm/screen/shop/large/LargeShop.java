package dev.matswuuu.beeswarm.screen.shop.large;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LargeShop {

    String name;
    LargeShopScreen screen;
    List<PreviewShopItemElement> previewItems;

    public LargeShop(String name, List<PreviewShopItemElement> previewItems) {
        this.name = name;
        this.previewItems = previewItems;
        this.screen = new LargeShopScreen(this);
    }

    public PreviewShopItemElement getPreviewItem(String itemName) {
        return previewItems.stream()
                .filter(item -> item.getName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

    public void loadItem(FullShopItemElement item) {
        previewItems.stream()
                .filter(v -> v.getName().equals(item.getName()))
                .findFirst()
                .ifPresent(v -> {
                    v.addChild(item);
                    v.setFullShopItemElement(item);
                });
    }

}
