package org.matswuuu.structures.antaccessor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.utils.Utils;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.dialog.DialogModule;

@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntAccessorManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;
    ItemManager itemManager;
    AntChallengeManager antChallengeManager;

    @Override
    public void initialize() {
        val location = worldManager.getLocation("antaccessor");
        structureManager.addStructure(new AntAccessor(location));
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        val structure = event.getStructure();
        if (!(structure instanceof AntAccessor)) return;

        val user = event.getUser();
        val items = user.getItems();
        val antPass = itemManager.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            Utils.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            return;
        }

        antChallengeManager.start(user);

        user.setCooldown(structure.getUuid());
    }

}
