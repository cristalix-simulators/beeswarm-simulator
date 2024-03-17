package org.matswuuu.item.craftable.usable.fieldboost.dice;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.item.craftable.usable.fieldboost.dice.DiceItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.List;
import java.util.Random;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class DiceItemManager implements Listener {
    UserManager userManager;
    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;


    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof DiceItem diceItem)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val random = new Random();
        val fields = fieldManager.getFields().values().toArray();
        val field = (Field) fields[random.nextInt(fields.length)];

        fieldEffectManager.execute(user, field, diceItem);
        userManager.removeItem(user, diceItem, 1);
    }
}