package org.matswuuu.item.ingredients.craftable.usable;

import lombok.Getter;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.structures.Worlds;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.core.display.messages.Mod;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.stream.Collectors;

@Getter
public class FieldEffect extends Effect {
    private final Field field;

    public FieldEffect(String name, HashMap<Stats, Double> buffs, double duration, int max, Field field, Player player) {
        super(name, buffs, duration, max);
        this.field = field;

        controlParticles(player);
    }

    @Override
    public void remove(User user) {
        user.getEffects().remove(name);

        val player = user.getPlayer();
        new ModTransfer()
                .writeString(name)
                .send("beeswarm:rem_effect", player);

        field.getArea().forEach(fb -> fb.setBoostPercent(0));

        val pos1 = field.getPos1();
        new ModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[1])
                .writeInt(pos1[2])
                .send("bss:field_boost_rem", player);
    }

    public void controlParticles(Player player) {
        val fields = Arrays.stream(Field.values())
                .filter(f -> f.getWorlds().equals(Worlds.getWorld(player.getWorld())))
                .collect(Collectors.toList());

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        if (fields.contains(field))
            new ModTransfer()
                    .writeInt(pos1[0])
                    .writeInt(pos1[2])
                    .writeInt(pos2[0])
                    .writeInt(pos2[2])
                    .writeInt(pos1[1])
                    .send("bss:field_boost_add", player);
        else
            new ModTransfer()
                    .writeInt(pos1[0])
                    .writeInt(pos1[1])
                    .writeInt(pos1[2])
                    .send("bss:field_boost_rem", player);
    }
}
