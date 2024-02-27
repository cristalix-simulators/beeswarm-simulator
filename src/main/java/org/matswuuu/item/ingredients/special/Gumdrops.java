package org.matswuuu.item.ingredients.special;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.matswuuu.field.Field;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.item.ingredients.craftable.Craftable;
import org.matswuuu.item.ingredients.craftable.usable.Usable;
import org.matswuuu.user.User;
import org.matswuuu.utils.Utils;

import java.util.HashMap;

@Getter
public class Gumdrops implements Craftable, Usable, Special {
    @Getter
    private static Gumdrops instance;

    private final String name = "Липкая слизь";
    private final String localizedName = "gumdrops";
    private final HashMap<Item, Integer> craftCost = new HashMap<Item, Integer>(){{
        put(Treat.BLUEBERRY, 3);
        put(Treat.STRAWBERRY, 3);
        put(Treat.PINEAPPLE, 3);
    }};
    private final String description = "Применяется на поле, чтобы покрыть часть липкой слизью";
    private final String description2 = description;

    public Gumdrops() {
        instance = this;

        Craftable.items.add(this);
        Item.items.add(this);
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

        val radius = 3;
        val pos1 = location.clone().add(radius, 0, radius);
        val pos2 = location.clone().add(-radius, 0, -radius);

        val blocks = Utils.getVolume(pos1, pos2);
        blocks.remove(0);
        blocks.remove(radius * 2 - 1);
        blocks.remove(blocks.size() - 1);
        blocks.remove(blocks.size() - radius * 2);

        blocks.forEach(b -> {
            val fb = Field.getBlock(b.getBlock());
            if (fb != null) fb.setGoo();
        });

        user.removeItem(this, 1);
    }
}
