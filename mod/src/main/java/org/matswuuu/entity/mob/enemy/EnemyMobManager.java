package org.matswuuu.entity.mob.enemy;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager {
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    Set<Consumer<EnemyMob>> onMobDiesConsumers = new HashSet<>();
    BeeManager beeManager;

    public EnemyMobManager(BeeManager beeManager)  {
        this.beeManager = beeManager;

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val mob : new HashSet<>(mobs.values())) {
                if (mob.getHealth() <= 0) {
                    new ModTransfer()
                            .writeUUID(mob.getUuid())
                            .send("bss:defeat_mob");

                    for (val consumer : onMobDiesConsumers)
                        consumer.accept(mob);
                }
            }
        });
    }

    public void onMobDies(Consumer<EnemyMob> consumer) {
        onMobDiesConsumers.add(consumer);
    }

    public void addMob(EnemyMob mob) {
        mobs.put(mob.getUuid(), mob);
    }

    public void removeMob(EnemyMob mob) {
        mobs.entrySet().removeIf(e -> e.getValue().equals(mob));
        beeManager.getTargetMobs().removeIf(m -> m.equals(mob));

        mob.remove();
    }
}
