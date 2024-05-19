package org.matswuuu.structures.dispenser;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class DispenserManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;
    UserRepository userRepository;

    @Override
    public void initialize() {
        val jsonArray = GsonUtility.readJsonArray("structures/dispenser.json");
        for (val j : jsonArray)
            for (val dispenser : deserialize(j))
                structureManager.createStructure(dispenser);
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof Dispenser dispenser)) return;

        val user = event.getUser();
        user.setCooldown(dispenser.getUuid());
        for (val e : dispenser.getItems().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue());

        MessageUtil.sendMessage(user, "beeswarm.success");
    }

    private List<Dispenser> deserialize(JsonElement json) {
        val jsonObject = json.getAsJsonObject();

        val dispensers = new ArrayList<Dispenser>();

        val name = jsonObject.get("name").getAsString();
        val cooldown = jsonObject.get("cooldown").getAsInt();
        val timeUnit = TimeUnit.valueOf(jsonObject.get("timeUnit").getAsString());
        val items = GsonUtility.getItemMap(jsonObject.get("items"));

        for (val world : worldManager.getWorlds()) {
            val points = world.map().getBuildWorldState().getPoints().get("dispenser");
            if (points == null) continue;

            for (val point : points) {
                if (!point.getTag().equals(name)) continue;

                val location = worldManager.getLocation(world.getWorld(), point);
                dispensers.add(new Dispenser(location, cooldown, timeUnit, items));
            }
        }

        return dispensers;
    }

}
