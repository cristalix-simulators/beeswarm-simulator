package org.matswuuu.item.special.cloud;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.mob.UserIntersectEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = CloudVial.class, files = {"cloudVial"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class CloudManager implements Manager, JsonDeserializer<CloudVial> {

    UserRepository userRepository;
    FieldManager fieldManager;
    Map<UUID, Boolean> clouds = new HashMap<>();

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof CloudVial cloudVial)) return;

        val user = event.getUser();
        val field = fieldManager.getField(user);

        spawnCloud(user, field);
        userRepository.changeItemAmount(user, cloudVial, -1);
    }

    @EventHandler
    public void onUserIntersectsEntityBB(UserIntersectEntityBBEvent event) {
        val uuid = event.getMobUuid();
        if (!clouds.containsKey(uuid) || clouds.get(uuid)) return;

        val user = event.getUser();
        val state = event.isIntersects();

        clouds.put(uuid, state);
        userRepository.changeStats(user, Stats.POLLEN, state ? 0.25 : -0.25);
    }

    private void spawnCloud(User user, Field field) {
        val uuid = UUID.randomUUID();
        clouds.put(uuid, false);

        val b = field.getRandomFlowerBlock().getBlock();
        val outData = new AdvancedModTransfer()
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

    @Override
    public CloudVial deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();

        return new CloudVial(name, localizedName, description);
    }

}
