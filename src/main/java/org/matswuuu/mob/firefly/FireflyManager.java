package org.matswuuu.mob.firefly;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.DayTimeChangeEvent;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class FireflyManager implements InitializableManager {

    final Set<UUID> fireflies = new HashSet<>();
    final UserRepository userRepository;
    final ItemService itemService;
    final FieldService fieldService;

    int amount;
    String[] fields;
    Map<String, Integer> itemReward;
    Field currentField;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("challenge/firefly.json");
        amount = jsonObject.get("amount").getAsInt();
        fields = GsonUtility.getGson(jsonObject.get("fields"), String[].class);
        itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
    }

    @EventHandler
    public void onDayTimeChangeEvent(DayTimeChangeEvent event) {
        if (event.isDay()) {
            fireflies.clear();
            new AdvancedModTransfer().send("bss:remove_fireflies");

            return;
        }

        val random = new Random();
        currentField = fieldService.getField(
                fields[random.nextInt(fields.length)]);

        val outData = new AdvancedModTransfer()
                .writeString(currentField.getWorld())
                .writeItem(Utils.getProfileSkull("bee/firefly"));

        for (int i = 0; i < amount; i++) {
            val uuid = UUID.randomUUID();
            fireflies.add(uuid);

            val block = currentField.getRandomFlowerBlock().getBlock();
            outData.writeUUID(uuid)
                    .writeInt(block.getX())
                    .writeInt(block.getY())
                    .writeInt(block.getZ());
        }

        outData.send("bss:spawn_fireflies");
    }

    @EventHandler
    public void onUserIntersectEntityBB(UserIntersectEntityBBEvent event) {
        val uuid = event.getMobUuid();
        if (!fireflies.contains(uuid)) return;

        val user = event.getUser();
        val random = new Random();
        val itemEntry = new ArrayList<>(itemReward.entrySet())
                .get(random.nextInt(itemReward.size()));
        val item = itemEntry.getKey();
        val amount = itemEntry.getValue();
        userRepository.changeItemAmount(user, item, amount);

        log.info("{}({}) collected firefly {}:{}",
                user.getPlayer().getName(), user.getUuid(), item, amount);

        val mid = fieldService.getMid(currentField).getBlock();
        val radius = (int) Math.sqrt(currentField.getArea().size());
        val blocks = Utils.getRelativeBlocks(mid, radius, 1, true, true, true);

        val outData = new AdvancedModTransfer().writeUUID(uuid);
        for (val b : blocks)
            outData.writeInt(b.getX())
                    .writeInt(b.getY())
                    .writeInt(b.getZ());

        val block = currentField.getRandomFlowerBlock().getBlock();
        outData.writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .send("bss:move_firefly", user);
    }

}
