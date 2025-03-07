package dev.matswuuu.beeswarm.item.shopitem;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserEquipShopItemListener {

    UserRepository userRepository;

    @GenericEventHandler(inheritedEvents = true)
    public void onUserEquipShopItem(UserEquipShopItemEvent<?> event) {
        var gamePlayer = event.getGamePlayer();
        var item = event.getCurrentItem();
        var part = item.getPart();

        ModTransferManager.get().send(ModTransferChannel.ITEM_EQUIPMENT_UPDATE, gamePlayer, List.of(item.getName()));

        gamePlayer.getEquipment().put(part, item);

        // todo: fix
        var equippedItem = gamePlayer.getEquipment().get(part);
        if (!equippedItem.equals(item)) StatUtil.merge(gamePlayer, item.getBuffs(), -1);
    }

}
