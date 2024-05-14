package org.matswuuu.structures.windshrine;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.structures.StructureManager;
import org.matswuuu.structures.WorldManager;
import org.matswuuu.structures.converter.InstantConverter;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class WindShrineManager implements InitializableManager {

    WorldManager worldManager;
    StructureManager structureManager;

    @Override
    public void initialize() {
//        for (val world : worldManager.getWorlds().values()) {
//            val points = world.map().getBuildWorldState().getPoints().get("windshrine");
//            if (points == null) continue;
//
//            for (val point : points)
//                structureManager.addStructure(new WindShrine(world.worldName(), point.getV3()));
//        }
    }

    @EventHandler
    public void onPlayerPressStructure(UserPressStructureEvent event) {
        if (!(event.getStructure() instanceof WindShrine)) return;
    }

}
