package org.matswuuu.item.ingredients.craftable.usable;

import lombok.*;
import me.func.mod.Anime;
import org.matswuuu.hive.bee.token.Boost;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;

import java.util.*;

@Getter
public enum BoostItem implements Craftable, Usable, Boost {
    BLUE_EXTRACT("Синий экстракт",
            "Дает 25% синей пыльцы на 10 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.BLUEBERRY, 50);
           //     put(ROYAL_JELLY, 10);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.BLUE_POLLEN, 0.25);
            }},
            600),
    RED_EXTRACT("Красный экстракт",
            "Дает 25% красной пыльцы на 10 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.STRAWBERRY, 50);
            //    put(ROYAL_JELLY, 10);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.RED_POLLEN, 0.25);
            }},
            600),
    ENZYME("Фермент",
            "Дает +10% мгновенной конвертации и 25% конвертации на 10 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.PINEAPPLE, 50);
             //   put(ROYAL_JELLY, 10);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.INSTANT_CONVERSION, 0.1);
                put(Stats.CONVERT_RATE, 0.25);
            }},
            600),
    OIL("Масло",
            "Дает 20% скорости на 10 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.SUNFLOWER_SEED, 50);
              //  put(ROYAL_JELLY, 10);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.MOVE_SPEED, 1.0);
            }},
            600),
    GLUE("Клей",
            "Дает 25% пыльцы с пчел и инструментов на 10 минут.",
            new HashMap<Item, Integer>(){{
              //  put(GUMDROPS, 50);
          //      put(ROYAL_JELLY, 10);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.TOOL_POLLEN, 0.25);
                put(Stats.BEE_POLLEN, 0.25);
            }},
            600),
    TROPICAL_DRINK("Тропический коктель",
            "Дает 25% белой пыльцы и 5% критического шанса на 10 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.COCONUT, 10);
                put(ENZYME, 2);
                put(OIL, 2);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.CRITICAL_CHANCE, 0.05);
                put(Stats.WHITE_POLLEN, 0.25);
            }},
            600),
    PURPLE_POTION("Фиолетовый яд",
            "Дает 25% вместимости и улучшенные эффекты красного и синего экстрактов на 15 минут.",
            new HashMap<Item, Integer>(){{
                put(RED_EXTRACT, 3);
                put(BLUE_EXTRACT, 3);
                put(GLUE, 3);
                put(Treat.NEON_BERRY, 3);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.CAPACITY_MULTIPLIER, 0.25);
                put(Stats.CONVERT_RATE, 0.25);
                put(Stats.RED_POLLEN, 0.5);
                put(Stats.BLUE_POLLEN, 0.5);
                put(Stats.TOOL_POLLEN, 0.3);
                put(Stats.BEE_POLLEN, 0.3);
            }},
            900, new BoostItem[]{RED_EXTRACT, BLUE_EXTRACT, GLUE}),
    SUPER_SMOOTHIE("Супер-смузи",
            "Дает многочисленные бусты на 20 минут.",
            new HashMap<Item, Integer>(){{
                put(Treat.NEON_BERRY, 3);
                //put(SpecialItem.STAR_JELLY, 3);
                put(PURPLE_POTION, 3);
                put(TROPICAL_DRINK, 6);
            }},
            new HashMap<Stats, Double>(){{
                put(Stats.CAPACITY_MULTIPLIER, 0.5);
                put(Stats.RED_POLLEN, 0.6);
                put(Stats.BLUE_POLLEN, 0.6);
                put(Stats.WHITE_POLLEN, 0.6);
                put(Stats.TOOL_POLLEN, 0.4);
                put(Stats.BEE_POLLEN, 0.4);
                put(Stats.CONVERT_RATE, 0.5);
                put(Stats.INSTANT_CONVERSION, 0.12);
                put(Stats.SUPER_CRITICAL_CHANCE, 0.01);
                put(Stats.CRITICAL_CHANCE, 0.06);
                put(Stats.MOVE_SPEED, 2.0);
            }},
            1200, new BoostItem[]{RED_EXTRACT, BLUE_EXTRACT, GLUE, ENZYME, OIL, TROPICAL_DRINK, PURPLE_POTION}),
    ;

    private final String name;
    private final String description2;

    private final HashMap<Item, Integer> craftCost;

    private final int max = 1;
    private final String texture = name().toLowerCase();
    private final double duration;
    private final HashMap<Stats, Double> buffs;
    private final BoostItem[] stop;

    private final String description;

    BoostItem(String name, String description2, HashMap<Item, Integer> craftCost, HashMap<Stats, Double> buffs,
          int duration, BoostItem[] stop) {
        this.name = name;
        this.description2 = description2;
        this.craftCost = craftCost;
        this.buffs = buffs;
        this.duration = duration;
        this.stop = stop;

        val builder = new StringBuilder();

        builder.append("§5§lЭффекты\n");
        for (val entry : buffs.entrySet()) {
            builder.append(
                    String.format("§7 %s §c%s \n", entry.getKey().getName(), entry.getValue()));
        }

        builder.append(String.format("§e§lДлительность \n §7%s\n", Utils.formatTime(duration)));

        if (stop.length > 0) {
            builder.append("§c§lБлокирует\n");
            for (val item : stop) {
                builder.append(
                        String.format("§7 %s\n", item.getName()));
            }
        }

        description = builder.toString();

        Craftable.items.add(this);
        Item.items.add(this);
    }

    BoostItem(String name, String description2, HashMap<Item, Integer> craftCost, HashMap<Stats, Double> buffs, int duration) {
        this(name, description2, craftCost, buffs, duration, new BoostItem[0]);
    }

    @Override
    public void use(User user) {
        for (val item : stop) {
            val itemName = item.getTexture();
            val effect = user.getEffects().get(itemName);

            if (effect != null) effect.remove(user);
        }

        for (val item : values()) {
            if (Arrays.asList(item.getStop()).contains(this) &&
                    user.getEffects().containsKey(item.getTexture())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

        Boost.super.activate(user);
        user.removeItem(this, 1);
    }
}
