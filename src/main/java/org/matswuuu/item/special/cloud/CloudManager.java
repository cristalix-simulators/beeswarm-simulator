package org.matswuuu.item.special.cloud;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public final class CloudManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    Map<UUID, Boolean> clouds = new HashMap<>();

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof CloudVial cloudVial)) return;

        var user = event.getUser();
        var field = fieldService.getField(user);

        spawnCloud(user, field);
        userRepository.changeItemAmount(user, cloudVial, -1);
    }

    @EventHandler
    public void onUserIntersectsEntityBB(UserIntersectEntityBBEvent event) {
        var uuid = event.getMobUuid();
        if (!clouds.containsKey(uuid) || clouds.get(uuid)) return;

        var user = event.getUser();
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
