package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpikeSpawnerTask implements Runnable {

    List<Spike> spikes = new ArrayList<>();
    int spikeAmount;
    Field field;

    @NonFinal
    int tick;

    public SpikeSpawnerTask(int spikeAmount, Field field) {
        this.spikeAmount = spikeAmount;
        this.field = field;
    }

    @Override
    public void run() {
        if (tick == 2) {
            spikes.forEach(Spike::appear);
        } else if (tick == 4) {
            spikes.clear();

            var args = new ArrayList<>();
            args.add(field.getWorld());

            for (int i = 0; i < spikeAmount; i++) {
                var location = field.getRandomFlowerBlock().getLocation();
                var spike = new Spike(location);
                new TokenSpawnEvent<>(spike).callEvent();

                args.add(spike.getEntityId());
                spikes.add(spike);
            }

            ModTransferManager.get().sendAll("bss:vicious-circles", args.toArray());

            tick = 0;
            return;
        }

        tick++;
    }

}
