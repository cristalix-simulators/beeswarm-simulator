package dev.matswuuu.beeswarm.bee.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.sprukkit.library.event.mod.ModLoadedEvent;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerModLoadedBeeDataEventListener
        implements ApplicationListener<ModLoadedEvent> {

    List<BeeType> beeTypes;

    @Override
    public void onApplicationEvent(ModLoadedEvent event) {
        var player = event.getPlayer();

        var sorted = new ArrayList<>(beeTypes);
        beeTypes.sort(Comparator.comparing(BeeType::rarity));

        ModTransferManager.get().send(ModTransferChannel.BEE_DATA_LOAD, player, sorted);
    }

}
