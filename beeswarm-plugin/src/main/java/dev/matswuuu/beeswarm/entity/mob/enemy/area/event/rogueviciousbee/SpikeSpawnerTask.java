package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike.Spike;
import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpikeSpawnerTask implements Runnable {

    List<Spike> spikes = new ArrayList<>();
    int spikeAmount;
    Field field;
    World world;

    @NonFinal
    int tick;

    public SpikeSpawnerTask(int spikeAmount, Field field) {
        this.spikeAmount = spikeAmount;
        this.field = field;
        this.world = field.getRandomFlowerBlock().getLocation().getWorld();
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
                var spike = Spike.builder().location(location).build();
                new TokenSpawnEvent<>(spike).callEvent();

                args.add(spike.getEntityId());
                spikes.add(spike);
            }

            ModTransferManager.get().sendAll(
                    ModTransferChannel.SPAWN_ROGUE_VICIOUS_BEE_CIRCLES, world, args.toArray());

            tick = 0;
            return;
        }

        tick++;
    }

}
