package dev.matswuuu.beeswarm.mob.enemymob.areamob.event.rogueviciousbee;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.scheduler.Scheduler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpikeSpawnerTask implements Runnable {

    int spikeAmount;
    Field field;

    public SpikeSpawnerTask(int spikeAmount, Field field) {
        this.spikeAmount = spikeAmount;
        this.field = field;
    }

    @Override
    public void run() {
        var args = new ArrayList<>();
        args.add(field.getWorld());

        for (int i = 0; i < spikeAmount; i++) {
            var block = field.getRandomFlowerBlock().getBlock();
            args.add(block.getX());
            args.add(block.getY());
            args.add(block.getZ());
        }

        ModTransferManager.get().sendAll("bss:load-vicious", args.toArray());
    }

}
