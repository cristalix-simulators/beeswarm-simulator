package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Scheduler(period = 20)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SprinklerExecutorTask implements Runnable {

    SortedMap<Integer, Sprinkler> rateMap = new TreeMap<>();
    Map<Sprinkler, Map<UUID, List<SprinklerData>>> active;
    FieldService fieldService;

    @NonFinal
    int tick = 1;

    @Autowired
    public SprinklerExecutorTask(SprinklerManager sprinklerManager, ItemService itemService,
                                 FieldService fieldService) {
        this.active = sprinklerManager.getActive();
        this.fieldService = fieldService;

//        for (var v : itemService.getItems(Sprinkler.class))
//            rateMap.put(v.getRate(), v);
    }

    @Override
    public void run() {
//        for (var e : rateMap.entrySet()) {
//            var k = e.getKey();
//            var v = e.getValue();
//
//            if (tick % k == 0) execute(v);
//        }
//
//        tick++;
//        if (tick == rateMap.lastKey()) tick = 1;
    }

    private void execute(Sprinkler sprinkler) {
//        if (!active.containsKey(sprinkler)) return;
//
//        for (var list : active.get(sprinkler).values()) {
//            for (var sprinklerData : list) {
//                var radius = sprinkler.getRadius();
//                var mid = sprinklerData.block().getLocation().getBlock();
//                var loc1 = mid.getRelative(radius, -1, radius).getLocation();
//                var loc2 = mid.getRelative(-radius, -1, -radius).getLocation();
//
//                for (var l : Utils.getVolume(loc1, loc2)) {
//                    var fb = fieldService.getFlowerBlock(l.getBlock());
//                    if (fb != null) fb.increase();
//                }
//            }
//        }
    }

}
