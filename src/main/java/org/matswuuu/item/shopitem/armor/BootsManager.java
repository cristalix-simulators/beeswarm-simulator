package org.matswuuu.item.shopitem.armor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.EventListener;
import org.matswuuu.events.PlayerMove;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;

import java.util.function.Consumer;

@Getter
@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BootsManager {
    FieldManager fieldManager;
    UserManager userManager;

    @Inject
    public BootsManager(FieldManager fieldManager, UserManager userManager) {
        this.fieldManager = fieldManager;
        this.userManager = userManager;

        Consumer<Player> playerConsumer = player -> {
            val loc = player.getLocation().clone().subtract(0, 1,0);
            val fb = fieldManager.getBlock(loc.getBlock());
            if ((fb == null) || (fb.getBlock().getType() != Material.WOOL)) return;

            val user = userManager.getUser(player);
            if (!user.getEquipment().containsKey(User.Equipment.BOOTS)) return;

            fb.decrease();
            fieldManager.addPollen(player, fb, user.getStats().get(Stats.MOVEMENT_COLLECTION));
        };

        PlayerMove.moveConsumers.add(playerConsumer);
    }
}
