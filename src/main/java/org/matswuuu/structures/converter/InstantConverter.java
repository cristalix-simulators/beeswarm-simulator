package org.matswuuu.structures.converter;

import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.hive.bee.token.Ability;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.Worlds;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import static org.matswuuu.item.ingredients.Other.TICKET;

public class InstantConverter extends Structure {

    public InstantConverter(int x, int y, int z, int id) {
        super(x, y, z, "INSTANT_CONVERTER_" + id, 15 * 60);
    }

    @Override
    public void press(User user) {
        val ticket = user.getItems().get(TICKET);
        if ((ticket == null) || (ticket == 0)) {
            Anime.killboardMessage(user.getPlayer(), "§cУ Вас нет билетов!");
            return;
        }

        if (convert(user)) {
            super.press(user);
            user.removeItem(TICKET, 1);
        }
    }

    public static boolean convert(User user) {
        val pollen = user.getPollen();
        if (pollen == 0) {
            Anime.killboardMessage(user.getPlayer(), "§cУ Вас нет пыльцы!");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }
}
