package org.matswuuu.item.craftable.usable.fieldboost.dice;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.Manager;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.item.craftable.usable.fieldboost.dice.DiceItem;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.util.Random;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItemManager {
    UserManager userManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;

    @Inject
    public DiceItemManager(UserManager userManager, ItemManager itemManager,
                           FieldManager fieldManager, FieldEffectManager fieldEffectManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.fieldEffectManager = fieldEffectManager;

        ModTransfer.registerChannel(DiceItem.CHANNEL, (p, data) ->
                use(itemManager.getItem(data.readString()), p));
    }

    public void use(AbstractItem item, Player player) {
        val user = userManager.getUser(player);
        val diceItem = (DiceItem) item;
        val random = new Random();
        val fields = fieldManager.getFields().values().toArray();
        val field = (Field) fields[random.nextInt(fields.length)];

        fieldEffectManager.execute(user, field, diceItem);
        userManager.removeItem(user, diceItem, 1);
    }
}