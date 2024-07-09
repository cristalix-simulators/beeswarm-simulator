package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureService;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class InstantConverterManager implements StructureExecutor<InstantConverter> {

    BeeSwarmWorldService beeSwarmWorldService;
    StructureService structureService;
    UserRepository userRepository;
    ItemService itemService;

    public void initialize() {
//        var id = 0;
//        for (var world : worldService.getWorlds()) {
//            var points = world.getMap().getBuildWorldState().getPoints().get("converter");
//            if (points == null) continue;
//
//            for (var point : points) {
//                var location = worldService.getLocation(world.getWorld(), point);
//
//                structureManager.createStructure(new InstantConverter(String.valueOf(id), location));
//                id++;
//            }
//        }
    }

    @Override
    public boolean execute(User user, InstantConverter structure) {
        var items = user.getItems();
        var ticket = itemService.getItem("ticket");

        if (!items.containsKey(ticket)) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            return false;
        }

        if (convert(user)) {
            userRepository.changeItemAmount(user, ticket, -1);
            return true;
        }

        return false;
    }

    @Override
    public Class<InstantConverter> getStructureClass() {
        return null;
    }

    public boolean convert(User user) {
        var pollen = user.getPollen();

        if (pollen == 0) {
            MessageUtil.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }

}
