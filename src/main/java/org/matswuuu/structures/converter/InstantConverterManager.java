package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.structures.RequiredStructure;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.StructureExecutor;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@RequiredStructure(clazz = InstantConverter.class)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InstantConverterManager implements StructureExecutor<InstantConverter> {

    WorldManager worldManager;
    StructureManager structureManager;
    UserRepository userRepository;
    ItemManager itemManager;

    @Override
    public void initialize() {
        var id = 0;
        for (val world : worldManager.getWorlds()) {
            val points = world.map().getBuildWorldState().getPoints().get("converter");
            if (points == null) continue;

            for (val point : points) {
                val location = worldManager.getLocation(world.getWorld(), point);

                structureManager.createStructure(new InstantConverter(String.valueOf(id), location));
                id++;
            }
        }
    }

    @Override
    public boolean execute(User user, InstantConverter structure) {
        val items = user.getItems();
        val ticket = itemManager.getItem("ticket");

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
