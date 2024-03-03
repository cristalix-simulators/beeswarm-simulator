package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class InstantConverterManager implements StructureManager {
    private final UserManager userManager;

    public Structure createStructure(int x1, int y1, int z1, int id) {
        val structure = new InstantConverter(x1, y1, z1, id);
        structures.add(structure);

        return structure;
    }

    @Override
    public void press(Player player, Structure structure) {
        val user = userManager.getUser(player);
        val items = user.getItems();

        if (!items.containsKey(TCIKET)) {
            Anime.killboardMessage(player, "§cУ Вас нет билетов!");
            return;
        }

        if (convert(player)) {
            StructureManager.super.press(user);
            userManager.removeItem(TICKET, 1);
        }
    }

    public boolean convert(Player player) {
        val user = userManager.getUser(player);
        val pollen = user.getPollen();

        if (pollen == 0) {
            Anime.killboardMessage(player, "§cУ Вас нет пыльцы!");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }
}
