package dev.matswuuu.beeswarm.mob.firefly;

import dev.matswuuu.beeswarm.event.DayTimeChangeEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserIntersectEntityBBEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.GsonUtility;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class FireflyManager implements Listener {

    final Set<UUID> fireflies = new HashSet<>();
    final UserRepository userRepository;
    final ItemService itemService;
    final FieldService fieldService;

    int amount;
    String[] fields;
    Map<String, Integer> itemReward;
    Field currentField;

    public void initialize() {
        var jsonObject = GsonUtility.readJsonObject("challenge/firefly.json");
        amount = jsonObject.get("amount").getAsInt();
        fields = GsonUtility.getGson(jsonObject.get("fields"), String[].class);
        itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
    }

    @EventHandler
    public void onDayTimeChangeEvent(DayTimeChangeEvent event) {
        if (event.isDay()) {
            fireflies.clear();
            new AdvancedModTransfer().sendToEveryone("bss:remove_fireflies");

            return;
        }

        var random = new Random();
        currentField = fieldService.getField(
                fields[random.nextInt(fields.length)]);

        var outData = new AdvancedModTransfer()
                .writeString(currentField.getWorld())
                .writeItem(Utils.getProfileSkull("bee/firefly"));

        for (int i = 0; i < amount; i++) {
            var uuid = UUID.randomUUID();
            fireflies.add(uuid);

            var block = currentField.getRandomFlowerBlock().getBlock();
            outData.writeUUID(uuid)
                    .writeInt(block.getX())
                    .writeInt(block.getY())
                    .writeInt(block.getZ());
        }

        outData.sendToEveryone("bss:spawn_fireflies");
    }

    @EventHandler
    public void onUserIntersectEntityBB(UserIntersectEntityBBEvent event) {
        var uuid = event.getMobUuid();
        if (!fireflies.contains(uuid)) return;

        var user = event.getGamePlayer();
        var random = new Random();
        var itemEntry = new ArrayList<>(itemReward.entrySet())
                .get(random.nextInt(itemReward.size()));
        var item = itemEntry.getKey();
        var amount = itemEntry.getValue();
        userRepository.changeItemAmount(user, item, amount);

        log.info("{}({}) collected firefly {}:{}",
                user.getPlayer().getName(), user.getId(), item, amount);

        var mid = fieldService.getMid(currentField).getBlock();
        var radius = (int) Math.sqrt(currentField.getArea().size());
        var blocks = Utils.getRelativeBlocks(mid, radius, 1, true, true, true);

        var outData = new AdvancedModTransfer().writeUUID(uuid);
        for (var b : blocks)
            outData.writeInt(b.getX())
                    .writeInt(b.getY())
                    .writeInt(b.getZ());

        var block = currentField.getRandomFlowerBlock().getBlock();
        outData.writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .send("bss:move_firefly", user);
    }

}
