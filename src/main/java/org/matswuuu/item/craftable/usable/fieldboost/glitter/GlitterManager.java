package org.matswuuu.item.craftable.usable.fieldboost.glitter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlitterManager {
    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;

    @Inject
    public GlitterManager(UserManager userManager, ItemManager itemManager,
                          FieldManager fieldManager, FieldEffectManager fieldEffectManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.fieldEffectManager = fieldEffectManager;

        ModTransfer.registerChannel(Glitter.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    private void use(AbstractItem item, Player player) {
        val glitter = (Glitter) item;
        val user = userManager.getUser(player);
        val location = player.getLocation().clone().subtract(0, 1, 0);

        val field = fieldManager.getField(location.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "§cВы должны находиться на поле!");
            return;
        }

        fieldEffectManager.execute(user, field, glitter);
        userManager.removeItem(user, glitter, 1);
    }
}
