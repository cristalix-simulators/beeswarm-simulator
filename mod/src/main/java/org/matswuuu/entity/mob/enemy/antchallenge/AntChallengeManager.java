package org.matswuuu.entity.mob.enemy.antchallenge;

import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.EnemyMobManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.V3;

import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AntChallengeManager implements InitializableManager {

    final TextInfo info = new TextInfo();
    final Set<Ant> ants = new HashSet<>();
    final EntityManager entityManager;
    final EnemyMobManager enemyMobManager;

    AxisAlignedBB aabb;
    long timeStarted;
    int round;
    int score;
    long collected;
    long required;
    Lawnmower lawnmower;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:ant_field_load", this::loadField);
        AdvancedModTransfer.registerChannel("bss:ant_start", data -> start());
        AdvancedModTransfer.registerChannel("bss:ant_new_round", this::startNewRound);
        AdvancedModTransfer.registerChannel("bss:ant_update", data -> collected = data.readLong());
        AdvancedModTransfer.registerChannel("bss:spawn_lawnmower", this::spawnLawnmower);
        AdvancedModTransfer.registerChannel("bss:ant_time_end", data -> end());
    }

    private void removeMob(Ant mob) {
        enemyMobManager.removeEntity(mob);
        ants.remove(mob);
    }

    private void loadField(AdvancedModTransfer data) {
        val x1 = data.readDouble();
        val z1 = data.readDouble();
        val x2 = data.readDouble();
        val z2 = data.readDouble();
        val y = data.readDouble();

        aabb = AxisAlignedBB.of(x1, y, z1, x2, y + 15, z2);
    }

    private void start() {
        timeStarted = System.currentTimeMillis();
        round = 1;
        score = 0;
        collected = 0;
        required = 2_000;

        info.onPreTick(e -> update());
        WorldContext.add(info);
    }

    private void update() {
        val pAabb = Enginex.getPlayer().getEntityBoundingBox();
        if (!aabb.intersects(pAabb)) {
            end();
            new AdvancedModTransfer().send("bss:ant_end");
            return;
        }

        val duration = 60 * 5;
        val timeLeft = duration - (System.currentTimeMillis() - timeStarted) / 1_000;
        val minutes = (int) timeLeft / 60;
        val seconds = (int) timeLeft % 60;

        info.update(minutes, seconds, round, score, collected, required);
    }

    private void end() {
        for (val ant : new HashSet<>(ants))
            removeMob(ant);

        if (lawnmower != null) lawnmower.entityDie();

        WorldContext.remove(info);
    }

    private void startNewRound(AdvancedModTransfer data) {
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
            val speed = data.readDouble();
            val width = data.readFloat();
            val height = data.readFloat();

            val ant = new Ant(uuid, speed, texture, width, height, new V3(x, y, z), maxHealth);
            ant.onEntityDie(mob -> {
                score++;
                removeMob(ant);
            });

            ants.add(ant);
            enemyMobManager.addEntity(ant);
        }
    }

    private void spawnLawnmower(AdvancedModTransfer data) {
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
        lawnmower.onEntityDie(entityManager::removeEntity);

        entityManager.addEntity(lawnmower);
    }

}
