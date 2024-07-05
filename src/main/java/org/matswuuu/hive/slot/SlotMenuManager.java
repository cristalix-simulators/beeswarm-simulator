package org.matswuuu.hive.slot;

import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.matswuuu.event.hive.PlayerUseSlotItemEvent;
import org.matswuuu.guide.GuideService;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.TreeMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotMenuManager {

    ItemService itemService;
    GuideService guideService;
    TreeMap<Long, Integer> bondPerLevel;

    public void openSlot(User user, int index) {
        var bees = user.getBees();
        if (bees.size() - 1 < index) return;
        var bee = bees.get(index);
        var texture = Utils.getTexturedItemStack("honeycomb");

        var outData = new AdvancedModTransfer().writeItem(texture);
        if (bee == null) {
            outData.send("bss:open_empty_slot", user);
        } else {
            var beeType = bee.getBeeType();
            outData.writeString(beeType.getRarity().toString())
                    .writeItem(Utils.getProfileSkull("bee/" + beeType.getName() + "_bee"))
                    .writeString(beeType.getLocalizedName())
                    .writeInt(beeType.getDamage())
                    .writeInt(bee.getGatherAmount())
                    .writeInt(bee.getProductionAmount())
                    .writeInt(bee.getLevel())
                    .writeLong(bee.getBond())
                    .writeLong(bondPerLevel.higherKey(bee.getBond()))
                    .writeBoolean(bee.isGifted())
                    .send("bss:open_slot", user);
        }
    }

    @MessageHandler(channel = "bss:slot_item_use")
    public void useItem(Player player, AdvancedModTransfer data) {
        var index = data.readInt();
        var item = itemService.getItem(data.readString());
        var amount = data.readInt();

        new PlayerUseSlotItemEvent(player, index, item, amount, data).callEvent();

        guideService.sendNextPath(player, 1);
    }

}
