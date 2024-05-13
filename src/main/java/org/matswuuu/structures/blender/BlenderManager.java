package org.matswuuu.structures.blender;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.CraftableItem;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class BlenderManager implements InitializableManager {

    Map<User, BlenderItem> active = new HashMap<>();
    WorldManager worldManager;
    StructureManager structureManager;
    UserRepository userRepository;
    ItemManager itemManager;

    @Override
    public void initialize() {
        for (val world : worldManager.getWorlds().values()) {
            val points = world.map().getBuildWorldState().getPoints().get("blender");
            if (points == null) continue;

            for (val point : points)
                structureManager.addStructure(new Blender(world.worldName(), point.getV3()));
        }

        AdvancedModTransfer.registerUserChannel("bss:blender_new", this::craft);
        AdvancedModTransfer.registerUserChannel("bss:blender_stop", (u, _) -> stop(u));
        AdvancedModTransfer.registerUserChannel("bss:blender_end", (u, _) -> end(u));
        AdvancedModTransfer.registerUserChannel("bss:blender_speed", (u, _) -> speed(u));
    }

    @EventHandler
    public void oUserPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof Blender)) return;

        User user = event.getUser();
        val outData = new AdvancedModTransfer();

        List<CraftableItem> values = itemManager.getItems(CraftableItem.class);
        for (val item : values) {
            val craftCost = item.getCost();

            outData.writeString(item.getName())
                    .writeString(item.getName())
                    .writeString(String.format("§7 %s", item.getDescription()));

            val craftItems = new StringBuilder();
            val craftValues = new StringBuilder();

            for (val entry : craftCost.entrySet()) {
                craftItems.append(entry.getKey()).append(".");
                craftValues.append(entry.getValue()).append(".");
            }

            outData.writeString(craftItems.toString())
                    .writeString(craftValues.toString());

            var total = 0;
            for (val entry : craftCost.entrySet()) {
                val i = user.getItems().get(itemManager.getItem(entry.getKey()));
                if (i == null) {
                    total = 0;
                    break;
                }

                val max = i / entry.getValue();
                if ((total > max) || (total == 0)) total = max;
            }

            outData.writeInt(total);
        }

        outData.send("bss:blender_start", user);
    }

    public void craft(User user, AdvancedModTransfer data) {
        val item = (CraftableItem) itemManager.getItem(data.readString());
        val amount = data.readInt();

        val entries = item.getCost().entrySet();

        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            userRepository.changeItemAmount(user, itemManager.getItem(k), v * amount);
        }
        active.put(user, new BlenderItem(item, amount));
    }

    public void stop(User user) {
        val blenderItem = active.get(user);
        val entries = blenderItem.getItem().getCost().entrySet();
        for (val e : entries) {
            val k = e.getKey();
            val v = e.getValue();

            userRepository.changeItemAmount(user, itemManager.getItem(k), v * blenderItem.getAmount());
        }

        active.remove(user);
    }

    public void end(User user) {
        val blenderItem = active.get(user);
        userRepository.changeItemAmount(user, blenderItem.getItem(), blenderItem.getAmount());

        active.remove(user);
    }

    public void speed(User user) {
        val blenderItem = active.get(user);
        val item = blenderItem.getItem();
        val amount = blenderItem.getAmount();
        val ticket = itemManager.getItem("ticket");

        userRepository.changeItemAmount(user, item, amount);
        userRepository.changeItemAmount(user, ticket, amount);

        active.remove(user);
    }

    private void craftOpen(User user) {
        val blenderItem = active.get(user);
        val item = blenderItem.getItem();
        val amount = blenderItem.getAmount();
        val started = blenderItem.getStarted();

        val ticket = itemManager.getItem("ticket");
        val ticketsAmount = user.getItems().get(ticket);
        val tickets = ticketsAmount == null ? 0 : ticketsAmount;

        new ModTransfer()
                .writeString(item.getName())
                .writeString(item.getName())
                .writeInt(amount)
                .writeLong(started)
                .writeBoolean(tickets >= amount)
                .send("bss:blender_craft", user.getPlayer());
    }

}
