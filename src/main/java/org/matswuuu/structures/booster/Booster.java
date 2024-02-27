package org.matswuuu.structures.booster;

import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.item.ingredients.craftable.usable.Glitter;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

import static org.matswuuu.item.ingredients.Other.TICKET;

public class Booster extends Structure {
    private final Field.FieldColor color;

    public Booster(int x, int y, int z, Field.FieldColor color) {
        super(x, y, z, "BOOSTER_" + color.name(), 60 * 60);
        this.color = color;
    }

    @Override
    public void press(User user) {
        super.press(user);

        val random = new Random();
        val fields = Arrays.stream(Field.values())
                .filter(f -> f.getFieldColor().equals(color))
                .collect(Collectors.toList());

        val field = fields.get(random.nextInt(fields.size()));
        Glitter.use(user, field, 1);
    }
}
