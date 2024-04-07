package org.matswuuu.structures.windshrine;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.utils.annotations.Manager;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class WindShrineManager implements Listener {
    @EventHandler
    public void onPlayerPressStructure(PlayerPressStructureEvent event) {
        val structure = event.getStructure();
        if (!(structure instanceof WindShrine)) return;
        val player = event.getPlayer();


    }
}
