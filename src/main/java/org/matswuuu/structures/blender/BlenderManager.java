package org.matswuuu.structures.blender;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.data.User;

import java.util.ArrayList;
import java.util.List;

@RequiredStructure(clazz = Blender.class)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BlenderManager implements StructureExecutor<Blender> {

    List<CraftableItem> craftableItems = new ArrayList<>();
    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    StructureManager structureManager;

    @Override
    public void initialize() {
//        val location = beeSwarmWorldService.getLocation("blender");
//        structureManager.createStructure(new Blender(location));
//
//        craftableItems.addAll(itemService.getItems(CraftableItem.class));
//
//        AdvancedModTransfer.registerUserChannel("bss:request_blender", this::load);
//        AdvancedModTransfer.registerUserChannel("bss:urequest_blender", this::update);
//        AdvancedModTransfer.registerUserChannel("bss:blender_start", this::start);
//        AdvancedModTransfer.registerUserChannel("bss:blender_end", this::end);
//        AdvancedModTransfer.registerUserChannel("bss:blender_speed", this::speed);
    }

    @Override
    public boolean execute(User user, Blender structure) {
        val blenderItem = user.getBlenderItem();
        if ((blenderItem != null) && blenderItem.isEnded()) end(user);

        new AdvancedModTransfer().send("bss:open_blender", user);

        return false;
    }

    private void load(User user, AdvancedModTransfer data) {
        val outData = new AdvancedModTransfer();

        for (val item : craftableItems)
            outData.writeString(item.getName())
                    .writeString(item.getLocalizedName())
                    .writeString(item.getDescription())
                    .writeMap(item.getCost());

        outData.send("bss:load_blender", user);
    }

    private int getTotal(User user, CraftableItem item) {
        val userItems = user.getItems();

        var total = 0;
        for (val e : item.getCost().entrySet()) {
            val i = itemService.getItem(e.getKey());
            if (!userItems.containsKey(i)) break;

            val amount = userItems.get(i) / e.getValue();
            if ((total > amount) || (total == 0)) total = amount;
        }

        return total;
    }

    private void update(User user, AdvancedModTransfer data) {
        val outData = new AdvancedModTransfer();

        val blenderItem = user.getBlenderItem();
        if (blenderItem == null) {
            for (val item : craftableItems) {
                val total = getTotal(user, item);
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
        val item = (CraftableItem) itemService.getItem(data.readString());
        val amount = data.readInt();
        val total = getTotal(user, item);
        if (total < amount) return;

        for (val e : item.getCost().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), -e.getValue() * amount);

        user.setBlenderItem(new BlenderItem(item.getName(), amount));
    }

    private void end(User user, AdvancedModTransfer data) {
        val blenderItem = user.getBlenderItem();
        if (blenderItem == null) return;

        user.setBlenderItem(null);

        val amount = blenderItem.getAmount();
        val item = (CraftableItem) itemService.getItem(blenderItem.getItemName());
        for (val e : item.getCost().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue() * amount);
    }

    private void speed(User user, AdvancedModTransfer data) {
        val blenderItem = user.getBlenderItem();
        if (blenderItem == null) return;

        val userItems = user.getItems();
        val amount = blenderItem.getAmount();
        val ticket = itemService.getItem("ticket");
        if (!userItems.containsKey(ticket) || userItems.get(ticket) < amount) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            return;
        }

        userRepository.changeItemAmount(user, ticket, -amount);
        end(user);
    }

    private void end(User user) {
        val blenderItem = user.getBlenderItem();
        val item = itemService.getItem(blenderItem.getItemName());

        userRepository.changeItemAmount(user, item, blenderItem.getAmount());
        user.setBlenderItem(null);
    }

}
