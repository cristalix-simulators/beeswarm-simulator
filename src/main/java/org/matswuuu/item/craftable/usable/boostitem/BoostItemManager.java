package org.matswuuu.item.craftable.usable.boostitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItemManager {
    UserManager userManager;
    ItemManager itemManager;
    Map<String, BoostItem> boostItems = new HashMap<>();

    @Inject
    public BoostItemManager(UserManager userManager, ItemManager itemManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;

        ModTransfer.registerChannel(BoostItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    private void use(AbstractItem item, Player player) {
        val user = userManager.getUser(player);
        val usableItem = (UsableItem) item;
        val effects = user.getEffects();

        val stop = ((BoostItem) item).getStop();
        for (val i : stop) {
            val effect = effects.get(i);
            if (effect != null) effect.remove(user);
        }

        for (val i : boostItems.values()) {
            if (i.getStop().equals(item) &&
                    effects.containsKey(i.getName())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

        new Effect(item.getName(), item.getb)
        activate(user);
        userManager.removeItem(user, item, 1);
    }
}