package dev.matswuuu.beeswarm.item;

public interface InventoryItem {

    default Category getCategory() {
        return Category.OTHER;
    }

    enum Category {
        EGG,
        TREAT,
        USABLE,
        OTHER
    }

}
