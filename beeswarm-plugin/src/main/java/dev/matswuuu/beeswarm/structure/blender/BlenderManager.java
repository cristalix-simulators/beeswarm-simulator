package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BlenderManager implements Listener {

    GameWorldService gameWorldService;
    StructureService structureService;

    UserRepository userRepository;
    ItemService itemService;

    @NonFinal
    Blender blender;

    @PostConstruct
    public void init() {
        this.blender = structureService.getSingleStructure(Blender.class);

//        AdvancedModTransfer.registerUserChannel("bss:request_blender", this::load);
//        AdvancedModTransfer.registerUserChannel("bss:urequest_blender", this::update);
//        AdvancedModTransfer.registerUserChannel("bss:blender_start", this::start);
//        AdvancedModTransfer.registerUserChannel("bss:blender_end", this::end);
//        AdvancedModTransfer.registerUserChannel("bss:blender_speed", this::speed);
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Blender> event) {
        var user = event.getGamePlayer();
        var blenderItem = user.getBlenderItem();

        if (blenderItem != null) {
            if (blenderItem.isEnded()) end(user);
            else {
                ModTransferManager.get().send(ModTransferChannel.BLENDER_IS_CRAFT_SCREEN_LOADED, user);
                return;
            }
        }

        ModTransferManager.get().send(ModTransferChannel.BLENDER_IS_CHOICE_SCREEN_LOADED, user);
    }

    @MessageHandler(ModTransferChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD)
    public void onUserRequestBlenderChoiceScreenLoad(@Sender Player player) {
        ModTransferManager.get().send(ModTransferChannel.BLENDER_CHOICE_SCREEN_LOAD,
                player, blender.getItems());
    }

    @MessageHandler(ModTransferChannel.BLENDER_REQUEST_CRAFT_SCREEN_LOAD)
    public void onUserRequestCraftScreenLoad(@Sender User user) {

    }


//
//    private int getTotal(User user, CraftableItem item) {
//        var userItems = user.getItems();
//
//        var total = 0;
//        for (var e : item.getCost().entrySet()) {
//            var i = itemService.getItem(e.getKey());
//            if (!userItems.containsKey(i)) break;
//
//            var amount = userItems.get(i) / e.getValue();
//            if ((total > amount) || (total == 0)) total = amount;
//        }
//
//        return total;
//    }
//
//    private void update(User user, AdvancedModTransfer data) {
//        var outData = new AdvancedModTransfer();
//
//        var blenderItem = user.getBlenderItem();
//        if (blenderItem == null) {
//            for (var item : craftableItems) {
//                var total = getTotal(user, item);
//                outData.writeString(item.getName()).writeInt(total);
//            }
//            outData.send("bss:update_blender", user);
//        } else {
//            outData.writeString(blenderItem.getItemName())
//                    .writeLong(blenderItem.getTimeCompleted())
//                    .writeInt(blenderItem.getAmount())
//                    .send("bss:open_active_blender", user);
//        }
//    }
//
//    private void start(User user, AdvancedModTransfer data) {
//        var item = (CraftableItem) itemService.getItem(data.readString());
//        var amount = data.readInt();
//        var total = getTotal(user, item);
//        if (total < amount) return;
//
//        for (var e : item.getCost().entrySet())
//            userRepository.changeItemAmount(user, e.getKey(), -e.getValue() * amount);
//
//        user.setBlenderItem(new BlenderItem(item.getName(), amount));
//    }
//
//    private void end(User user, AdvancedModTransfer data) {
//        var blenderItem = user.getBlenderItem();
//        if (blenderItem == null) return;
//
//        user.setBlenderItem(null);
//
//        var amount = blenderItem.getAmount();
//        var item = (CraftableItem) itemService.getItem(blenderItem.getItemName());
//        for (var e : item.getCost().entrySet())
//            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);
//    }
//
//    private void speed(User user, AdvancedModTransfer data) {
//        var blenderItem = user.getBlenderItem();
//        if (blenderItem == null) return;
//
//        var userItems = user.getItems();
//        var amount = blenderItem.getAmount();
//        var ticket = itemService.getItem("ticket");
//        if (!userItems.containsKey(ticket) || userItems.get(ticket) < amount) {
//            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
//            return;
//        }
//
//        userRepository.changeItemAmount(user, ticket, -amount);
//        end(user);
//    }
//
    private void end(User user) {
        var blenderItem = user.getBlenderItem();
        userRepository.changeItemAmount(user, blenderItem.getItemName(), blenderItem.getAmount());
        user.setBlenderItem(null);
    }

}
