package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.CraftableItem;
import dev.matswuuu.beeswarm.structure.StructureManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BlenderManager implements Listener {

    GameWorldService gameWorldService;
    UserRepository userRepository;
    StructureManager structureManager;
    ItemService itemService;

    @NonFinal
    List<CraftableItem> craftableItems;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("blender");
        structureManager.createStructure(new Blender(location));

//        craftableItems = itemService.getItems(CraftableItem.class);

//        AdvancedModTransfer.registerUserChannel("bss:request_blender", this::load);
//        AdvancedModTransfer.registerUserChannel("bss:urequest_blender", this::update);
//        AdvancedModTransfer.registerUserChannel("bss:blender_start", this::start);
//        AdvancedModTransfer.registerUserChannel("bss:blender_end", this::end);
//        AdvancedModTransfer.registerUserChannel("bss:blender_speed", this::speed);
    }

    @GenericEventHandler
    public boolean onUserPressStructure(UserPressStructureEvent<Blender> event) {
        var user = event.getGamePlayer();
        var blenderItem = user.getBlenderItem();
//        if ((blenderItem != null) && blenderItem.isEnded()) end(user);

//        new AdvancedModTransfer().send("bss:open_blender", user);

        return false;
    }

//    @MessageHandler("bss:request_blender")
//    private void load(User user, AdvancedModTransfer data) {
//        var outData = new AdvancedModTransfer();
//
//        for (var item : craftableItems)
//            outData.writeString(item.getName())
//                    .writeString(item.getLocalizedName())
//                    .writeString(item.getDescription())
//                    .writeMap(item.getCost());
//
//        outData.send("bss:load_blender", user);
//    }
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
//    private void end(User user) {
//        var blenderItem = user.getBlenderItem();
//        var item = itemService.getItem(blenderItem.getItemName());
//
//        userRepository.changeItemAmount(user, item, blenderItem.getAmount());
//        user.setBlenderItem(null);
//    }

}
