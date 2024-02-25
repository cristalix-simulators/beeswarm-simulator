package org.matswuuu.item.ingredients.craftable.usable.field;

import lombok.Getter;
import lombok.val;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.core.display.messages.Mod;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;

@Getter
public class FieldEffect extends Effect {
    private final Field field;

    private boolean wasOnField;

    public FieldEffect(String name, HashMap<Stats, Double> buffs, double duration, int max, Field field) {
        super(name, buffs, duration, max);
        this.field = field;

        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        new ModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:field_boost_add");
    }

    public void addStat(User user) {
        if (wasOnField) return;

        val stats = user.getStats();
        buffs.forEach((s, percent) -> stats.replace(s, stats.get(s) + percent));

        wasOnField = true;
    }

    public void removeStat(User user) {
        if (!wasOnField) return;

        val stats = user.getStats();
        buffs.forEach((s, percent) -> stats.replace(s, stats.get(s) - percent));

        wasOnField = false;
    }

    @Override
    public void remove(User user) {
        user.getEffects().remove(name);

        new ModTransfer()
                .writeString(name)
                .send("beeswarm:rem_effect", user.getPlayer());

        val pos1 = field.getPos1();
        new ModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[1])
                .writeInt(pos1[2])
                .send("bss:field_boost_rem");
    }
}
