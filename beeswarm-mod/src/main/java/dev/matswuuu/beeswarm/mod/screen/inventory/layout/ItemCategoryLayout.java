package dev.matswuuu.beeswarm.mod.screen.inventory.layout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.ControlElement;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.event.input.MouseRightReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.*;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemCategoryLayout extends HorizontalLayout {

    ControlElement selected;

    public ItemCategoryLayout() {
        setSpacing(14);
        setOriginX(Relative.LEFT.getX());
        setOriginY(Relative.BOTTOM.getY());
        setAlignX(Relative.LEFT.getX());
        setAlignY(Relative.TOP.getY());
    }

    private void select(ControlElement element) {
        if (selected != null) {
            selected.setSelected(false);
            selected.getConsumer().accept(false);
        }

        selected = element;
        element.setSelected(true);
        element.getConsumer().accept(true);
    }

    public ControlElement getControlElement(String imagePath, Consumer<Boolean> consumer) {
        val element = new ControlElement(imagePath, consumer,
                new V3(48, 40), new V3(48, 48), new V3(48, 56));
        element.setCarveCorners(true, true, false, false)
                .setCarveOutlines(true, true, false, true)
                .setTooltip(String.format(I18NPattern.INVENTORY_ITEM_CATEGORY_PATTERN, imagePath));
        element.registerEvent(MouseLeftReleaseEvent.class, event -> select(element));
        return element;
    }

    public void updateCategories(Collection<InventoryItem.Category> categories,
                                 Consumer<InventoryItem.Category> sortConsumer) {
        clearChilds();
        selected = null;

        val first = getControlElement("inventory", selected -> {
            if (selected) sortConsumer.accept(InventoryItem.Category.ALL);
        });
        select(first);
        addChild(first);

        val set = new TreeSet<InventoryItem.Category>(Comparator.comparingInt(Enum::ordinal));
        set.addAll(categories);
        for (val category : set) {
            val element = getControlElement(category.getTexture(), selected -> {
                if (selected) sortConsumer.accept(category);
            });
            addChild(element);
        }
    }

}
