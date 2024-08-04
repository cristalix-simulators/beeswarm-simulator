package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.hive.UserUseSlotItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.TreeMap;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SlotMenuManager {

    TreeMap<Long, Integer> bondPerLevel;

    public void openSlot(User user, int index) {
        var bees = user.getBees();
        if (bees.size() - 1 < index) return;
        var bee = bees.get(index);

        if (bee == null) {
            var texture = Utils.getTexturedItemStack("honeycomb");
            ModTransferManager.get().send("bss:open_empty_slot", user, index, texture);
        } else {
            var beeType = bee.getBeeType();
            ModTransferManager.get().send("bss:open_slot", user,
                    index,
                    beeType.getRarity().toString(),
                    Utils.getProfileSkull("bee/" + beeType.getName() + "_bee"),
                    beeType.getLocalizedName(),
                    beeType.getDamage(),
                    bee.getGatherAmount(),
                    bee.getProductionAmount(),
                    bee.getLevel(),
                    bee.getBond(),
                    bondPerLevel.higherKey(bee.getBond()),
                    bee.isGifted()
            );
        }
    }

    @MessageHandler("bss:slot_item_use")
    public void useItem(@Sender User user, AdvancedByteBuf data) {
        var index = data.readInt();
        var item = user.getItems().get(data.readString());
        if (item == null) return;

        new PlayerStartNextGuideStageEvent(user.getPlayer(), 1).callEvent();

        var amount = data.readLong();
        new UserUseSlotItemEvent<>(user, item, -amount, index, data).callEvent();
    }

}
