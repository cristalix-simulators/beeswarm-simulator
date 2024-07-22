package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.event.entity.EntityCollisionChangeEvent;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.sprukkit.event.EventManager;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AntChallengeManager implements Manager {

    final TextInfo info = new TextInfo();

    long timeStarted;
    int round;
    int score;
    long collected;
    long required;
    Lawnmower lawnmower;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
            val entity = event.getEntity();
            if (entity instanceof Ant && event.isIntersects())
                ModTransferManager.get().send("bss:spike_damage");
            else if (entity instanceof Lawnmower)
                ModTransferManager.get().send("bss:mob-attack", entity.getUuid());
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            if (event.getEntity() instanceof Ant) score++;
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:ant_start", data -> start());
        modTransferManager.registerContextChannel("bss:ant_new_round",
                AdvancedByteBuf.class, this::startNewRound);
        modTransferManager.registerChannel("bss:ant_update",
                data -> collected = data.readLong());
        modTransferManager.registerChannel("bss:ant_time_end", data -> end());
        modTransferManager.registerChannel("bss:spawn_lawnmower", Lawnmower.class,
                lawnmower -> new EntitySpawnEvent(lawnmower).call());
    }

    private void start() {
        timeStarted = System.currentTimeMillis();
        round = 1;
        score = 0;
        collected = 0;
        required = 2_000;
        info.registerEvent(PreTickEvent.class, event -> update());
        WorldContext.add(info);
    }

    private void update() {
        val duration = 60 * 5;
        val timeLeft = duration - (System.currentTimeMillis() - timeStarted) / 1_000;
        val minutes = (int) timeLeft / 60;
        val seconds = (int) timeLeft % 60;

        info.update(minutes, seconds, round, score, collected, required);
    }

    private void end() {
        if (lawnmower != null) new EntityDieEvent(lawnmower).call();
        WorldContext.remove(info);
    }

    private void startNewRound(ByteBufHandlerService byteBufHandlerService, AdvancedByteBuf data) {
        round = data.readInt();
        required = data.readLong();
        collected = 0;
        for (val ant : byteBufHandlerService.readCollection(data, Ant.class))
            new EntitySpawnEvent(ant).call();
    }

}
