package dev.matswuuu.beeswarm.structure.blender.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.structure.blender.Blender;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerPressStructureEventListener {



    @GenericEventHandler
    public void onEvent(UserPressStructureEvent<Blender> event) {
        var gamePlayer = event.getGamePlayer();
        var blenderItem = gamePlayer.getBlenderItem();

        if (blenderItem == null) {
            var blender = event.getStructure();
            var structureName = blender.getName();
            var items = blender.getItems();
            ModTransferManager.get().send(
                    MessageChannel.BLENDER_OPEN_CHOICE_SCREEN, gamePlayer, structureName, items);
        } else {
//            if (blenderItem.isEnded(getCraftTime(blenderItem))) {
//                end(gamePlayer, blenderItem.getAmount());
//            } else {
//                ModTransferManager.get().send(
//                        MessageChannel.BLENDER_IS_CRAFT_SCREEN_LOADED, gamePlayer);
//            }
        }
    }

}
