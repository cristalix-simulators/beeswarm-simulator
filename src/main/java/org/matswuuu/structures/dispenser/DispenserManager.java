package org.matswuuu.structures.dispenser;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.game.world.GameWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DispenserManager implements StructureExecutor<Dispenser> {

    GameWorldService gameWorldService;
    StructureService structureService;
    UserRepository userRepository;

    public void initialize() {
//        var jsonArray = GsonUtility.readJsonArray("structures/dispenser.json");
//        for (var j : jsonArray)
//            for (var dispenser : deserialize(j))
//                structureService.createStructure(dispenser);
    }

    @Override
    public boolean execute(User user, Dispenser structure) {
        for (var e : structure.getItems().entrySet())
            userRepository.changeItemAmount(user, e.getKey(), e.getValue());

        MessageUtil.sendMessage(user, "beeswarm.success");

        return true;
    }

    @Override
    public Class<Dispenser> getStructureClass() {
        return Dispenser.class;
    }

    private List<Dispenser> deserialize(JsonElement json) {
        var jsonObject = json.getAsJsonObject();

        var dispensers = new ArrayList<Dispenser>();

        var name = jsonObject.get("name").getAsString();
        var cooldown = jsonObject.get("cooldown").getAsInt();
        var timeUnit = TimeUnit.valueOf(jsonObject.get("timeUnit").getAsString());
        var items = GsonUtility.getItemMap(jsonObject.get("items"));

//        for (var world : worldService.getWorlds()) {
//            var points = world.getMap().getBuildWorldState().getPoints().get("dispenser");
//            if (points == null) continue;
//
//            for (var point : points) {
//                if (!point.getTag().equals(name)) continue;
//
//                var location = worldService.getLocation(world.getWorld(), point);
//                dispensers.add(new Dispenser(name, location, cooldown, timeUnit, items));
//            }
//        }

        return dispensers;
    }

}
