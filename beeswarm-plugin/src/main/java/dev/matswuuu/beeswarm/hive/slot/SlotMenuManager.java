package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.TreeMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotMenuManager {

    ItemService itemService;
    TreeMap<Long, Integer> bondPerLevel;

    public void openSlot(User user, int index) {
        var bees = user.getBees();
        if (bees.size() - 1 < index) return;
        var bee = bees.get(index);
        var texture = Utils.getTexturedItemStack("honeycomb");

//        var outData = new AdvancedModTransfer().writeInt(index);
//        if (bee == null) {
//            outData.writeItem(texture).send("bss:open_empty_slot", user);
//        } else {
//            var beeType = bee.getBeeType();
//            outData.writeString(beeType.getRarity().toString())
//                    .writeItem(Utils.getProfileSkull("bee/" + beeType.getName() + "_bee"))
//                    .writeString(beeType.getLocalizedName())
//                    .writeInt(beeType.getDamage())
//                    .writeInt(bee.getGatherAmount())
//                    .writeInt(bee.getProductionAmount())
//                    .writeInt(bee.getLevel())
//                    .writeLong(bee.getBond())
//                    .writeLong(bondPerLevel.higherKey(bee.getBond()))
//                    .writeBoolean(bee.isGifted())
//                    .send("bss:open_slot", user);
//        }
    }

    @MessageHandler("bss:slot_item_use")
    public void useItem(@Sender User user, AdvancedByteBuf data) {
        new PlayerStartNextGuideStageEvent(user.getPlayer(), 1).callEvent();

        var index = data.readInt();
        var item = itemService.getItem(data.readString());
        var amount = data.readInt();
        new UserUseSlotItemEvent<>(user, item, amount, index, data).callEvent();
    }

}
