package org.matswuuu.item.special.cloud;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.annotations.Manager;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class CloudManager implements Listener {

    FieldManager fieldManager;
    Set<UUID> clouds = new HashSet<>();

    @EventHandler
    public void onUserActivatesUsableItem(UserActivatesUsableItemEvent event) {
        if (!(event.getItem() instanceof CloudVial cloudVial)) return;

        val user = event.getUser();
        val field = fieldManager.getField(user);

        spawnCloud(user, field);
        user.changeItemAmount(cloudVial, -1);
    }

    @EventHandler
    public void onUserIntersectsEntityBB(UserIntersectEntityBBEvent event) {
        val uuid = event.getMobUuid();
        if (!clouds.contains(uuid)) return;

        val user = event.getUser();

        user.changeStats(Stats.POLLEN, event.isIntersects() ? 0.25 : -0.25);
    }

    private void spawnCloud(User user, Field field) {
        val uuid = UUID.randomUUID();
        clouds.add(uuid);

        val b = field.getRandomFlowerBlock().getBlock();
        val outData = new UserModTransfer()
                .writeUUID(uuid)
                .writeString(field.getWorld())
                .writeInt(300)
                .writeInt(b.getY());

        for (int i = 0; i < 5; i++) {
            val block = field.getRandomFlowerBlock().getBlock();

            outData.writeInt(block.getX())
                    .writeInt(block.getZ());
        }

        outData.send("bss:create_cloud", user);
    }

}
