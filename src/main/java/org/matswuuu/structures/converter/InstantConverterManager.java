package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;

@RequiredStructure(clazz = InstantConverter.class)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InstantConverterManager implements StructureExecutor<InstantConverter> {

    BeeSwarmWorldService beeSwarmWorldService;
    StructureManager structureManager;
    UserRepository userRepository;
    ItemService itemService;

    @Override
    public void initialize() {
//        var id = 0;
//        for (val world : worldService.getWorlds()) {
//            val points = world.getMap().getBuildWorldState().getPoints().get("converter");
//            if (points == null) continue;
//
//            for (val point : points) {
//                val location = worldService.getLocation(world.getWorld(), point);
//
//                structureManager.createStructure(new InstantConverter(String.valueOf(id), location));
//                id++;
//            }
//        }
    }

    @Override
    public boolean execute(User user, InstantConverter structure) {
        val items = user.getItems();
        val ticket = itemService.getItem("ticket");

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

    public boolean convert(User user) {
        val pollen = user.getPollen();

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
