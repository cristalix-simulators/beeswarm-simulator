package dev.matswuuu.beeswarm.mod.screen.inventory.layout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.ControlElement;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemCategoryLayout extends HorizontalLayout {

    ControlElement selected;
    boolean shown;

    public ItemCategoryLayout() {
        setSpacing(14);
        setOriginX(Relative.LEFT.getX());
        setOriginY(Relative.BOTTOM.getY());
        setAlignX(Relative.LEFT.getX());
        setAlignY(Relative.TOP.getY());
    }

    public void setShown(boolean shown) {
        this.shown = shown;
        for (val category : getChildren()) {
            category.setEnabled(shown);
        }
    }

    public ControlElement getControlElement(String imagePath, Consumer<Boolean> consumer) {
        val element = new ControlElement(imagePath, consumer,
                new V3(48, 40), new V3(48, 48), new V3(48, 56), new V3(48, 0));
        element.setCarveCorners(true, true, false, false)
                .setCarveOutlines(true, true, false, true)
                .setTooltip(String.format(I18NPattern.INVENTORY_ITEM_CATEGORY_PATTERN, imagePath))
                .setEnabled(shown);
        element.registerEvent(MouseLeftReleaseEvent.class, event -> setSelected(element));
        return element;
    }

    public void updateCategories(Collection<InventoryItem.Category> categories,
                                 Consumer<InventoryItem.Category> sortConsumer) {
        var index = selected == null ? 0 : getChildren().indexOf(selected);
        selected = null;
        clearChildren();

        val all = getControlElement("inventory", selected -> {
            if (selected) sortConsumer.accept(InventoryItem.Category.ALL);
        });
        addChild(all);

        val set = new TreeSet<InventoryItem.Category>(Comparator.comparingInt(Enum::ordinal));
        set.addAll(categories);
        for (val category : set) {
            val element = getControlElement(category.getTexture(), selected -> {
                if (selected) sortConsumer.accept(category);
            });
            addChild(element);
        }

        val children = getChildren();
        if (children.size() <= index) index = 0;
        setSelected((ControlElement) children.get(index));
    }

    public void setSelected(ControlElement element) {
        if (element.equals(selected)) return;

        if (selected != null) {
            selected.setSelected(false);
            selected.getConsumer().accept(false);
        }

        selected = element;
        element.setSelected(true);
        element.getConsumer().accept(true);
    }

}
