package org.matswuuu.user;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.Map;
import java.util.Objects;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserRepository implements Manager {

    ItemManager itemManager;

    public void changeHoneyAmount(User user, int amount) {
        user.setHoney(user.getHoney() + amount);
    }

    public void changePollenAmount(User user, int amount) {
        user.setPollen(user.getPollen() + amount);
    }

    public void changeItemAmount(User user, AbstractItem item, int amount) {
        val items = user.getItems();
        val contained = items.containsKey(item);

        items.merge(item, amount, Integer::sum);
        val itemAmount = items.get(item);

        val outData = new AdvancedModTransfer().writeString(item.getName());
        if (itemAmount <= 0) {
            items.remove(item);

            outData.send("bss:remove_item", user);
        } else if (!contained)
            outData.writeInt(itemManager.getIndex(item))
                    .writeString(item.getLocalizedName())
                    .writeString(item.getDescription())
                    .writeString(item.getClass().getSimpleName())
                    .writeBoolean(item instanceof UsableItem)
                    .writeBoolean(item instanceof RepeatableUsableItem)
                    .writeInt(items.get(item))
                    .send("bss:add_item", user);
        else
            outData.writeInt(itemAmount)
                    .send("bss:update_item", user);
    }

    public void changeItemAmount(User user, String itemName, int amount) {
        changeItemAmount(user, itemManager.getItem(itemName), amount);
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        val user = event.getUser();
        val name = event.getName();
        val amount = event.getAmount();

        switch (event.getCategory()) {
            case SUBSCRIPTION -> user.getSubscriptions().add(name);
            case GAME_CURRENCY -> {
                switch (name) {
                    case "honey" -> changeHoneyAmount(user, amount);
                }
            }
            case GAME_ITEM -> changeItemAmount(user, name, amount);
        }
    }

}
