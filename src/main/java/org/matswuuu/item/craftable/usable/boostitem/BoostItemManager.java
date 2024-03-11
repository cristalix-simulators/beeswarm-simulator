package org.matswuuu.item.craftable.usable.boostitem;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.apache.commons.io.IOUtils;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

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

    private void use(AbstractItem usableItem, Player player) {
        val user = userManager.getUser(player);
        val effects = user.getEffects();

        val stop = ((BoostItem) usableItem).getStop();
        for (val item : stop) {
            val effect = effects.get(item);
            if (effect != null) effect.remove(user);
        }

        for (val item : boostItems.values()) {
            if (item.getStop().equals(usableItem) &&
                    effects.containsKey(item.getName())) {
                Anime.killboardMessage(user.getPlayer(), "§cВы не можете применить предметы вместе!");
                return;
            }
        }

//        Boost.super.activate(user);
        userManager.removeItem(user, usableItem, 1);
    }
}