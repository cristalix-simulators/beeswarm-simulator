package dev.matswuuu.beeswarm.ald.inventory.layout;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import dev.matswuuu.beeswarm.ald.inventory.ControlElement;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.var;

import java.util.*;
import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemCategoryLayout extends HorizontalLayout {

    private static final Map<String, String> TEXTURE_MAP = new HashMap<>();

    static {
        TEXTURE_MAP.put("EGG", "basic-egg");
        TEXTURE_MAP.put("TREAT", "treat");
        TEXTURE_MAP.put("USABLE", "red-extract");
        TEXTURE_MAP.put("OTHER", "ticket");
        TEXTURE_MAP.put("MODIFIER", "item-modifier");
    }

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

    public void updateCategories(Collection<String> categories,
                                 Consumer<String> sortConsumer) {
        var index = selected == null ? 0 : getChildren().indexOf(selected);
        selected = null;
        clearChildren();

        val all = getControlElement("inventory", selected -> {
            if (selected) sortConsumer.accept("ALL");
        });
        addChild(all);

        val set = new TreeSet<String>(Comparator.comparingInt(v ->
                v.equals("ALL") ? -1 : ItemCategory.valueOf(v).ordinal()));
        set.addAll(categories);
        for (val category : set) {
            val element = getControlElement(TEXTURE_MAP.get(category), selected -> {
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
