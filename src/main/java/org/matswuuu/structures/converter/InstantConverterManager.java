package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.StructureManagerImpl;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InstantConverterManager implements StructureManager {
    WorldsManager worldsManager;
    StructureManagerImpl structureManager;
    UserManager userManager;
    ItemManager itemManager;

    @Inject
    public InstantConverterManager(WorldsManager worldsManager, StructureManagerImpl structureManager,
                                   UserManager userManager, ItemManager itemManager) {
        this.worldsManager = worldsManager;
        this.structureManager = structureManager;
        this.userManager = userManager;
        this.itemManager = itemManager;

        ModTransfer.registerChannel("bss:press_converter", (p, data) ->
                press(p, worldsManager.getStructure(data.readUUID())));
    }

    @Override
    public void press(Player player, Structure structure) {
        if (structureManager.checkCooldown(player, structure)) return;

        val user = userManager.getUser(player);
        val items = user.getItems();
        val ticket = itemManager.getItem("ticket");

        if (!items.containsKey(ticket)) {
            Anime.killboardMessage(player, "§cУ Вас нет билетов!");
            return;
        }

        if (convert(player)) {
            StructureManager.super.press(user, structure.getKey());
            userManager.removeItem(user, ticket, 1);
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
