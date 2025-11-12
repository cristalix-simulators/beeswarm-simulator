package dev.matswuuu.beeswarm.phenomenon.listener;

import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.phenomenon.PhenomenonService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmModLoadedPhenomenonEventListener
        implements BukkitEventListener<BeeSwarmModLoadedEvent> {

    PhenomenonService phenomenonService;

    @Override
    public void onEvent(BeeSwarmModLoadedEvent event) {
        var player = Set.of(event.getPlayer());
        var activePhenomenons = phenomenonService.getActivePhenomenons().values();
        for (var phenomenonData : activePhenomenons) {
            phenomenonService.sendPhenomenon(phenomenonData, player);
        }
    }

}
