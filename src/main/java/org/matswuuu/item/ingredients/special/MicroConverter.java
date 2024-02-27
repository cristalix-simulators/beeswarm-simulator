package org.matswuuu.item.ingredients.special;

import lombok.Getter;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.User;

@Getter
public class MicroConverter implements Item, Usable, Special  {
    @Getter
    private static MicroConverter instance;

    private final String name = "Микроконвертер";
    private final String localizedName = "microconverter";
    private final String description = "Моментально конвертирует всю пыльцу в мед";
    private final String description2 = description;

    public MicroConverter() {
        instance = this;

        Item.items.add(this);
    }

    @Override
    public void use(User user) {
        if (InstantConverter.convert(user)) user.removeItem(this, 1);
    }
}
