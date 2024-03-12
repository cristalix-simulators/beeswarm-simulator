package org.matswuuu.item.craftable.usable.boostitem;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.effect.EffectManagerImpl;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BoostItemManager {
    UserManager userManager;
    ItemManager itemManager;
    EffectManagerImpl effectManager;

    @Inject
    public BoostItemManager(UserManager userManager, ItemManager itemManager,
                            EffectManagerImpl effectManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.effectManager = effectManager;

        ModTransfer.registerChannel(BoostItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    private void use(AbstractItem item, Player player) {
        val user = userManager.getUser(player);
        val boostItem = (BoostItem) item;
        val effects = user.getEffects();

        val stop = boostItem.getStop();
        for (val i : stop) {
            val container = effects.get(i);
            if (container != null)
                effectManager.remove(user, container.getEffect());
        }

        List<BoostItem> boostItems = itemManager.getItems(BoostItem.class);
        for (val i : boostItems) {
            if (i.getStop().contains(item.getName()) &&
                    effects.containsKey(i.getName())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

        effectManager.execute(user, boostItem);
        userManager.removeItem(user, item, 1);
    }
}