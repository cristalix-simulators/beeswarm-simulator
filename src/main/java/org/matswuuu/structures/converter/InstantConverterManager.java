package org.matswuuu.structures.converter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.field.Field;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class InstantConverterManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;
    UserRepository userRepository;
    ItemManager itemManager;

    @Override
    public void initialize() {
        for (val world : worldManager.getWorlds().values()) {
            val points = world.map().getBuildWorldState().getPoints().get("converter");
            if (points == null) continue;

            for (val point : points) {
                val location = worldManager.getLocation(world.getWorld(), point);

                structureManager.addStructure(new InstantConverter(location));
            }
        }
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof InstantConverter instantConverter)) return;

        val user = event.getUser();
        val items = user.getItems();
        val ticket = itemManager.getItem("ticket");

        if (!items.containsKey(ticket)) {
            Utils.sendMessage(user, "beeswarm.instantconverter.notenoughttickets");
            return;
        }

        if (convert(user)) {
            user.setCooldown(instantConverter.getUuid());
            userRepository.changeItemAmount(user, ticket, -1);
        }
    }

    public boolean convert(User user) {
        val pollen = user.getPollen();

        if (pollen == 0) {
            Utils.sendMessage(user, "beeswarm.instantconverter.notenoughtpollen");
            return false;
        }

        user.setHoney(user.getHoney() +
                pollen * user.getStats().get(Stats.HONEY_PER_POLLEN));
        user.setPollen(0);

        return true;
    }

}
