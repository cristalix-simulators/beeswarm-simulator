package org.matswuuu.hive.bee.ability.beamstorm;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.Manager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = BeamStorm.class, files = {"beamStorm"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BeamStormManager implements Manager, JsonDeserializer<BeamStorm> {

    BeeSwarmPlugin beeSwarm;
    UserManager userManager;
    FieldManager fieldManager;
    BeeManager beeManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeamStorm)) return;

        val user = event.getUser();
        val field = fieldManager.getField(user);
        if (field == null) return;

        val amount = 15 + beeManager.getAverage(user);
        val gifted = beeManager.getBee(user, "photon").isGifted();

        summonBeamStorm(user, field, amount, gifted);
        Bukkit.getScheduler().scheduleSyncDelayedTask(beeSwarm, () ->
                summonBeamStorm(user, field, amount, gifted), 15);
    }

    private void summonBeamStorm(User user, Field field, long amount, boolean gifted) {
        val outData = new AdvancedModTransfer().writeBoolean(gifted);

        for (int i = 0; i < amount; i++) {
            val fb = field.getRandomFlowerBlock();

            userManager.collectPollen(user, fb, 10);

            outData.writeInt(fb.getX())
                    .writeInt(fb.getY())
                    .writeInt(fb.getZ());
        }

        outData.send("bss:beamstorm", user);
    }

    @Override
    public BeamStorm deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();

        return new BeamStorm(name, localizedName, description);
    }

}