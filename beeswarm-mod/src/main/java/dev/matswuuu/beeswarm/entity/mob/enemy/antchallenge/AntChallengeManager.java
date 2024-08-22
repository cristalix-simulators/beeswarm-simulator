package dev.matswuuu.beeswarm.entity.mob.enemy.antchallenge;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.AreaMob;
import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.block.BlockRightClick;
import dev.xdark.clientapi.util.ActionResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.WorldContext;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AntChallengeManager implements Manager {

    final TextInfo info = new TextInfo();
    final BeeManager beeManager;

    long timeStarted;
    int round;
    int score;
    long collected;
    long required;

    @Override
    public void registerEvents(EventManager eventManager) {
//        eventManager.registerEventHandler(EntityCollisionChangeEvent.class, event -> {
//            val entity = event.getEntity();
//            if (entity instanceof Ant && event.isIntersects())
//                ModTransferManager.get().send("bss:spike_damage");
//            else if (entity instanceof Lawnmower)
//                ModTransferManager.get().send("bss:mob-attack", entity.getUuid());
//        });
//        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
//            if (event.getEntity() instanceof Ant) score++;
//        });

        eventManager.registerEventHandler(EntitySpawnEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeManager.getTargetMobs().add((Ant) mob);
        });
        eventManager.registerEventHandler(EntityDieEvent.class, event -> {
            val mob = event.getEntity();
            if (mob instanceof Ant)
                beeManager.getTargetMobs().remove(mob);
        });

        Enginex.registerEvent(BlockRightClick.class, event -> {
            val position = event.getPosition();
            val block = Enginex.getWorld().getBlockState(
                    position.getX(), position.getY() + 1, position.getZ());
            event.setResult(block.getBlock().getId() == 51 ? ActionResult.FAIL : event.getResult());
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerCollectionChannel("bss:create-ants", Ant.class, this::spawnAnts);

        modTransferManager.registerChannel("bss:ant_start", data -> start());
        modTransferManager.registerContextChannel("bss:ant_new_round",
                AdvancedByteBuf.class, this::startNewRound);
        modTransferManager.registerChannel("bss:ant_update",
                data -> collected = data.readLong());
        modTransferManager.registerChannel("bss:ant_time_end", data -> end());
//        modTransferManager.registerChannel("bss:spawn_lawnmower", Lawnmower.class,
//                lawnmower -> new EntitySpawnEvent(lawnmower).call());
    }

    private void spawnAnts(Collection<Ant> ants) {
        for (val ant : ants)
            new EntitySpawnEvent<>(ant).call();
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
//        if (lawnmower != null) new EntityDieEvent(lawnmower).call();
        WorldContext.remove(info);
    }

    private void startNewRound(ByteBufHandlerService byteBufHandlerService, AdvancedByteBuf data) {
        round = data.readInt();
        required = data.readLong();
        collected = 0;
//        for (val ant : byteBufHandlerService.readCollection(data, Ant.class))
//            new EntitySpawnEvent(ant).call();
    }

}
