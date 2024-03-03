package org.matswuuu.structures.booster;

import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;


@Getter
public class Booster extends Structure {
    private final Field.FieldColor color;

    public Booster(int x1, int y1, int z1, Field.FieldColor color) {
        super(x1, y1, z1, "BOOSTER_" + color.name(), 60 * 60);
        this.color = color;
    }
}
