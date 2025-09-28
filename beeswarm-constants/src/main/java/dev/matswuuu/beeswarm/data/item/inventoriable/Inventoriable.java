package dev.matswuuu.beeswarm.data.item.inventoriable;

public interface Inventoriable {

    default ItemCategory getCategory() {
        return ItemCategory.OTHER;
    }

}
