package org.matswuuu.structures.blender;

import dev.matswuuu.game.player.GamePlayer;
import dev.matswuuu.game.world.GameWorldService;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.convert.ConversionService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BlenderManager implements StructureExecutor<Blender> {

    GameWorldService gameWorldService;
    UserRepository userRepository;
    StructureService structureService;
    ItemService itemService;

    @NonFinal
    List<CraftableItem> craftableItems;

    @PostConstruct
    public void init() {
        var location = gameWorldService.getUniquePointLocation("blender");
        structureService.createStructure(new Blender(location));

        craftableItems = itemService.getItems(CraftableItem.class);

        AdvancedModTransfer.registerUserChannel("bss:request_blender", this::load);
        AdvancedModTransfer.registerUserChannel("bss:urequest_blender", this::update);
        AdvancedModTransfer.registerUserChannel("bss:blender_start", this::start);
        AdvancedModTransfer.registerUserChannel("bss:blender_end", this::end);
        AdvancedModTransfer.registerUserChannel("bss:blender_speed", this::speed);
    }

    @Override
    public boolean execute(User user, Blender structure) {
        var blenderItem = user.getBlenderItem();
        if ((blenderItem != null) && blenderItem.isEnded()) end(user);

        new AdvancedModTransfer().send("bss:open_blender", user);

        return false;
    }

    @Override
    public Class<Blender> getStructureClass() {
        return Blender.class;
    }

    @MessageHandler(channel = "bss:request_blender")
    private void load(User user, AdvancedModTransfer data) {
        var outData = new AdvancedModTransfer();

        for (var item : craftableItems)
            outData.writeString(item.getName())
                    .writeString(item.getLocalizedName())
                    .writeString(item.getDescription())
                    .writeMap(item.getCost());

        outData.send("bss:load_blender", user);
    }

    private int getTotal(User user, CraftableItem item) {
        var userItems = user.getItems();

        var total = 0;
        for (var e : item.getCost().entrySet()) {
            var i = itemService.getItem(e.getKey());
            if (!userItems.containsKey(i)) break;

            var amount = userItems.get(i) / e.getValue();
            if ((total > amount) || (total == 0)) total = amount;
        }

        return total;
    }

    private void update(User user, AdvancedModTransfer data) {
        var outData = new AdvancedModTransfer();

        var blenderItem = user.getBlenderItem();
        if (blenderItem == null) {
            for (var item : craftableItems) {
                var total = getTotal(user, item);
                outData.writeString(item.getName()).writeInt(total);
            }
            outData.send("bss:update_blender", user);
        } else {
            outData.writeString(blenderItem.getItemName())
                    .writeLong(blenderItem.getTimeCompleted())
                    .writeInt(blenderItem.getAmount())
                    .send("bss:open_active_blender", user);
        }
    }

    private void start(User user, AdvancedModTransfer data) {
        var item = (CraftableItem) itemService.getItem(data.readString());
        var amount = data.readInt();
        var total = getTotal(user, item);
        if (total < amount) return;

        for (var e : item.getCost().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), -e.getValue() * amount);

        user.setBlenderItem(new BlenderItem(item.getName(), amount));
    }

    private void end(User user, AdvancedModTransfer data) {
        var blenderItem = user.getBlenderItem();
        if (blenderItem == null) return;

        user.setBlenderItem(null);

        var amount = blenderItem.getAmount();
        var item = (CraftableItem) itemService.getItem(blenderItem.getItemName());
        for (var e : item.getCost().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);
    }

    private void speed(User user, AdvancedModTransfer data) {
        var blenderItem = user.getBlenderItem();
        if (blenderItem == null) return;

        var userItems = user.getItems();
        var amount = blenderItem.getAmount();
        var ticket = itemService.getItem("ticket");
        if (!userItems.containsKey(ticket) || userItems.get(ticket) < amount) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            return;
        }

        userRepository.changeItemAmount(user, ticket, -amount);
        end(user);
    }

    private void end(User user) {
        var blenderItem = user.getBlenderItem();
        var item = itemService.getItem(blenderItem.getItemName());

        userRepository.changeItemAmount(user, item, blenderItem.getAmount());
        user.setBlenderItem(null);
    }

}
