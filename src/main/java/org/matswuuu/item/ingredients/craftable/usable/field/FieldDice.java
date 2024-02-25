package org.matswuuu.item.ingredients.craftable.usable.field;

import lombok.Getter;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.PlayerConsumer;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.field.Field;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.item.ingredients.craftable.usable.BoostItem;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.Random;
import java.util.function.Consumer;

@Getter
public enum FieldDice implements Craftable, Usable {
    FIELD_DICE("Игральная кость", 1.0,
            new HashMap<Item, Integer>(){{
                 put(BoostItem.BLUE_EXTRACT, 1);
                 put(BoostItem.RED_EXTRACT, 1);
                 put(BoostItem.ENZYME, 1);
            }}
    )
    ;
    private static final String EFFECT_NAME = "FIELD_BOOST";
    private static final double duration = 60 * 15;

    @PlayerConsumer
    public static final Consumer<Player> playerConsumer = player -> {
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = Field.getField(location.getBlock());
        if (field == null) return;

        val user = User.getUser(player);
        val effects = user.getEffects();

        val fieldEffect = (FieldEffect) effects.get(EFFECT_NAME);
        if ((fieldEffect != null) && field.equals(fieldEffect.getField()))
            fieldEffect.addStat(user);
        else if (fieldEffect != null)
            fieldEffect.removeStat(user);
    };

    private final String name;
    private final double percent;

    private final HashMap<Item, Integer> craftCost;
    private final String description;
    private final String description2;

    FieldDice(String name, Double percent, HashMap<Item, Integer> craftCost) {
        this.name = name;
        this.percent = percent;
        this.craftCost = craftCost;

        description = "При использовании дает" + percent * 100 + "% к пыльце на рандомном поле";
        description2 = description;

        Craftable.items.add(this);
        Item.items.add(this);
    }

    @Override
    public void use(User user) {
        val random = new Random();
        val fields = Field.values();
        val field = fields[random.nextInt(fields.length)];

        val buffs = new HashMap<Stats, Double>(){{
            put(Stats.POLLEN, percent);
        }};

        val effects = user.getEffects();
        if (effects.containsKey(EFFECT_NAME)) effects.get(EFFECT_NAME).remove(user);
        effects.computeIfAbsent(EFFECT_NAME, k ->
                new FieldEffect(EFFECT_NAME, buffs, duration, 1, field));
    // todo: баг, при повторном использовании не удаляет + с 1 меняется на 100
        new ModTransfer()
                .writeString(field.name().toLowerCase() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("beeswarm:add_effect", user.getPlayer());
    }
}
