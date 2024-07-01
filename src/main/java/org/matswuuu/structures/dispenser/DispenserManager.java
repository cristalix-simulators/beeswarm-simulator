package org.matswuuu.structures.dispenser;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RequiredStructure(clazz = Dispenser.class)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class DispenserManager implements StructureExecutor<Dispenser> {

    BeeSwarmWorldService beeSwarmWorldService;
    StructureManager structureManager;
    UserRepository userRepository;

    @Override
    public void initialize() {
        val jsonArray = GsonUtility.readJsonArray("structures/dispenser.json");
        for (val j : jsonArray)
            for (val dispenser : deserialize(j))
                structureManager.createStructure(dispenser);
    }

    @Override
    public boolean execute(User user, Dispenser structure) {
        for (val e : structure.getItems().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue());

        MessageUtil.sendMessage(user, "beeswarm.success");

        return true;
    }

    private List<Dispenser> deserialize(JsonElement json) {
        val jsonObject = json.getAsJsonObject();

        val dispensers = new ArrayList<Dispenser>();

        val name = jsonObject.get("name").getAsString();
        val cooldown = jsonObject.get("cooldown").getAsInt();
        val timeUnit = TimeUnit.valueOf(jsonObject.get("timeUnit").getAsString());
        val items = GsonUtility.getItemMap(jsonObject.get("items"));

//        for (val world : worldService.getWorlds()) {
//            val points = world.getMap().getBuildWorldState().getPoints().get("dispenser");
//            if (points == null) continue;
//
//            for (val point : points) {
//                if (!point.getTag().equals(name)) continue;
//
//                val location = worldService.getLocation(world.getWorld(), point);
//                dispensers.add(new Dispenser(name, location, cooldown, timeUnit, items));
//            }
//        }

        return dispensers;
    }

}
