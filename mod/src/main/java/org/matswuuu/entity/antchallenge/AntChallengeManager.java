package org.matswuuu.entity.antchallenge;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.entity.mob.enemy.EnemyMob;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class AntChallengeManager {
    final TextInfo info = new TextInfo();
    final Set<Ant> ants = new HashSet<>();
    final BeeManager beeManager;
    final EnemyMobManager enemyMobManager;

    AxisAlignedBB aabb;
    ScheduledFuture<?> timer;
    long timeStarted;
    int round;
    int score;
    long collected;
    long required;
    Lawnmower lawnmower;

    public AntChallengeManager(BeeManager beeManager, EnemyMobManager enemyMobManager) {
        this.beeManager = beeManager;
        this.enemyMobManager = enemyMobManager;

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val ant : ants)
                ant.attack();

            if ((lawnmower != null) &&
                    (lawnmower.getTimeCreated() < System.currentTimeMillis() - 3_000)) {
                if (lawnmower.isArrived()) {
                    lawnmower.remove();

                    new ModTransfer()
                            .writeUUID(lawnmower.getUuid())
                            .send("bss:lawnmower_arrive");
                } else
                    lawnmower.move();
            }
        });

        ModTransfer.registerChannel("bss:ant_field_load", this::loadField);
        ModTransfer.registerChannel("bss:ant_start", data -> start());
        ModTransfer.registerChannel("bss:ant_new_round", this::startNewRound);
        ModTransfer.registerChannel("bss:ant_update", data -> collected = data.readLong());
        ModTransfer.registerChannel("bss:spawn_lawnmower", this::spawnLawnmower);

        enemyMobManager.onMobDies(mob -> {
            score++;
            removeMob(mob);
        });
    }

    private void removeMob(EnemyMob mob) {
        enemyMobManager.removeMob(mob);
        ants.removeIf(m -> m.equals(mob));

        new ModTransfer()
                .writeUUID(mob.getUuid())
                .send("bss:despawn_mob");
    }

    private void loadField(ModTransfer data) {
        val x1 = data.readInt();
        val z1 = data.readInt();
        val x2 = data.readInt();
        val z2 = data.readInt();
        val y = data.readInt();

        aabb = AxisAlignedBB.of(x1, y, z1, x2, y + 15, z2);
    }

    private void start() {
        timeStarted = System.currentTimeMillis();
        round = 1;
        score = 0;
        required = 2_000;
        timer = Enginex.getClientApi().syncExecutorService()
                .scheduleAtFixedRate(this::update, 0, 1, TimeUnit.SECONDS);

        WorldContext.add(info);
    }

    private void update() {
        val pAabb = Enginex.getPlayer().getEntityBoundingBox();
        if (!aabb.intersects(pAabb)) {
            end();
            return;
        }

        val duration = 60 * 5;
        val timeLeft = duration - (System.currentTimeMillis() - timeStarted) / 1_000;
        if (timeLeft == 0) {
            end();
            return;
        }

        val minutes = (int) timeLeft / 60;
        val seconds = (int) timeLeft % 60;

        info.update(minutes, seconds, round, score, collected, required);
    }

    private void end() {
        for (val ant : new HashSet<>(ants))
            removeMob(ant);

        if (lawnmower != null)
            lawnmower.remove();

        timer.cancel(true);
        WorldContext.remove(info);

        new ModTransfer()
                .writeInt(score)
                .send("bss:ant_end");
    }

    private void startNewRound(ModTransfer data) {
        round = data.readInt();
        required = data.readLong();
        collected = 0;

        while (data.isReadable()) {
            val uuid = data.readUUID();
            val texture = data.readItem();
            val x = data.readInt();
            val y = data.readInt();
            val z = data.readInt();
            val maxHealth = data.readInt() + (round * 10);
            val despawnRadius = data.readInt();
            val speed = data.readDouble();
            val width = data.readFloat();
            val height = data.readFloat();

            val ant = new Ant(uuid, speed, texture, width, height, new V3(x, y, z), despawnRadius, maxHealth);
            ants.add(ant);
            enemyMobManager.addMob(ant);

            val targetMobs = beeManager.getTargetMobs();
            targetMobs.add(ant);
        }
    }

    private void spawnLawnmower(ModTransfer data) {
        val uuid = data.readUUID();
        val texture = data.readItem();
        val speed = data.readDouble();
        val width = data.readFloat();
        val height = data.readFloat();
        val x1 = data.readInt();
        val y1 = data.readInt();
        val z1 = data.readInt();
        val x2 = data.readInt();
        val y2 = data.readInt();
        val z2 = data.readInt();

        lawnmower = new Lawnmower(uuid, speed, texture, width, height, x1, y1, z1, new V3(x2, y2, z2));
    }
}
