package org.matswuuu.item.ingredients.craftable.usable;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.token.Boost;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

@Getter
public class Glitter implements Craftable, Usable, Boost {
    @Getter
    private static Glitter instance;

    public static final String EFFECT_NAME = "FIELD_BOOST";
    private static final double duration = 60 * 15;

    private final String name = "Блестящий порошок";
    private final String localizedName = "glitter";
    private final double percent = 1;

    private final HashMap<Item, Integer> craftCost = new HashMap<Item, Integer>(){{
        put(BoostItem.BLUE_EXTRACT, 1);
        put(BoostItem.RED_EXTRACT, 1);
        put(BoostItem.ENZYME, 1);
    }};
    private final String description = "При использовании дает " + percent * 100 + "% к пыльце на текущем поле";;
    private final String description2 = description;

    public Glitter() {
        instance = this;

        Craftable.items.add(this);
        Item.items.add(this);
    }

    public static void use(User user, Field field, double percent) {
        val buffs = new HashMap<Stats, Double>(){{
            put(Stats.POLLEN, percent);
        }};

        val effects = user.getEffects();
        if (effects.containsKey(EFFECT_NAME)) effects.get(EFFECT_NAME).remove(user);
        effects.put(EFFECT_NAME,
                new FieldEffect(EFFECT_NAME, buffs, duration, 0, field, user.getPlayer()));

        field.getArea().forEach(fb -> fb.setBoostPercent(percent));

        new ModTransfer()
                .writeString(EFFECT_NAME)
                .writeString(field.name().toLowerCase() + "_field")
                .writeInt((int) (percent * 100))
                .writeDouble(duration)
                .send("beeswarm:add_effect", user.getPlayer());
    }

    @Override
    public void use(User user) {
        val player = user.getPlayer();
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = Field.getField(location.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на поле!");
            return;
        }

        use(user, field, percent);
        user.removeItem(this, 1);
    }
}
