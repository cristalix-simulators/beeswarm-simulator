package org.matswuuu.user;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.utils.AdvancedModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class UserRepository implements Manager {

    ItemManager itemManager;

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

}
