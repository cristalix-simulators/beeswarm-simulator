package dev.matswuuu.beeswarm.mod.screen.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public abstract class AbstractShop {

    String name;

    abstract public AbstractItemElement getItem(String itemName);

    public boolean hasItem(String itemName) {
        return getItem(itemName) != null;
    }

}
