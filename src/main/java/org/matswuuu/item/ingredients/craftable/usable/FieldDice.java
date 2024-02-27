package org.matswuuu.item.ingredients.craftable.usable;

import lombok.Getter;
import lombok.val;
import org.matswuuu.field.Field;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.Random;

@Getter
public enum FieldDice implements Craftable, Usable {
    FIELD_DICE("Игральная кость", 1.0,
            new HashMap<Item, Integer>(){{
                 put(BoostItem.BLUE_EXTRACT, 1);
                 put(BoostItem.RED_EXTRACT, 1);
                 put(BoostItem.ENZYME, 1);
            }}
    ),
    SMOOTH_DICE("Гладкие кости", 2.0,
           new HashMap<Item, Integer>(){{
                put(FIELD_DICE, 3);
                put(BoostItem.OIL, 4);
                put(BoostItem.ENZYME, 1);
                // TODO: put(ROYAL_JELLY, 1);
            }}
    ),
    LOADED_DICE("Нечестные кости", 3.0,
            new HashMap<Item, Integer>(){{
                put(SMOOTH_DICE, 3);
                put(BoostItem.OIL, 12);
                put(BoostItem.ENZYME, 25);
                put(BoostItem.GLUE, 3);
            }}
    )
    ;
    private static final String EFFECT_NAME = "FIELD_BOOST";
    private static final double duration = 60 * 15;

    private final String name;
    private final double percent;

    private final HashMap<Item, Integer> craftCost;
    private final String description;
    private final String description2;

    FieldDice(String name, Double percent, HashMap<Item, Integer> craftCost) {
        this.name = name;
        this.percent = percent;
        this.craftCost = craftCost;

        description = "При использовании дает " + percent * 100 + "% к пыльце на случайном поле";
        description2 = description;

        Craftable.items.add(this);
        Item.items.add(this);
    }

    @Override
    public void use(User user) {
        val random = new Random();
        val fields = Field.values();
        val field = fields[random.nextInt(fields.length)];

        Glitter.use(user, field, percent);
        user.removeItem(this, 1);
    }
}
