package org.matswuuu.hive.slot;

import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.matswuuu.event.user.guide.PlayerStartNextGuideStageEvent;
import org.matswuuu.event.user.hive.UserUseSlotItemEvent;
import org.matswuuu.guide.GuideManager;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.TreeMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotMenuManager implements MessageListener {

    UserDataService userDataService;
    ItemService itemService;
    TreeMap<Long, Integer> bondPerLevel;

    public void openSlot(User user, int index) {
        var bees = user.getBees();
        if (bees.size() - 1 < index) return;
        var bee = bees.get(index);
        var texture = Utils.getTexturedItemStack("honeycomb");

        var outData = new AdvancedModTransfer().writeInt(index);
        if (bee == null) {
            outData.writeItem(texture).send("bss:open_empty_slot", user);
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
        new PlayerStartNextGuideStageEvent(player, 1).callEvent();

        var user = userDataService.getUser(player);
        var index = data.readInt();
        var item = itemService.getItem(data.readString());
        var amount = data.readInt();
        new UserUseSlotItemEvent(user, index, item, amount, data).callEvent();
    }

}
