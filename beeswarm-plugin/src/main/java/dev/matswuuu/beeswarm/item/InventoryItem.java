package dev.matswuuu.beeswarm.item;

public interface InventoryItem {

    enum Category {
        EGG,
        TREAT,
        USABLE,
        OTHER
    }

    default Category getCategory() {
        return Category.OTHER;
    }

}
