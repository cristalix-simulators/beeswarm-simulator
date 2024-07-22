package dev.matswuuu.beeswarm.item.special.cloud;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserIntersectEntityBBEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CloudManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    Map<UUID, Boolean> clouds = new HashMap<>();

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof CloudVial cloudVial)) return;

        var user = event.getGamePlayer();
        var field = fieldService.getField(user);

        spawnCloud(user, field);
        userRepository.changeItemAmount(user, cloudVial, -1);
    }

    @EventHandler
    public void onUserIntersectsEntityBB(UserIntersectEntityBBEvent event) {
        var uuid = event.getMobUuid();
        if (!clouds.containsKey(uuid) || clouds.get(uuid)) return;

        var user = event.getGamePlayer();
        var state = event.isIntersects();

        clouds.put(uuid, state);
        userRepository.changeStats(user, Stats.POLLEN, state ? 0.25 : -0.25);
    }

    private void spawnCloud(User user, Field field) {
        var uuid = UUID.randomUUID();
        clouds.put(uuid, false);

        var b = field.getRandomFlowerBlock().getBlock();
        var outData = new AdvancedModTransfer()
                .writeUUID(uuid)
                .writeString(field.getWorld())
                .writeInt(300)
                .writeInt(b.getY());

        for (int i = 0; i < 5; i++) {
            var block = field.getRandomFlowerBlock().getBlock();

            outData.writeInt(block.getX())
                    .writeInt(block.getZ());
        }

        outData.send("bss:create_cloud", user);
    }

}
