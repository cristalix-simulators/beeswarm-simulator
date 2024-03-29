package org.matswuuu.mob.enemy;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager {
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    Set<Consumer<EnemyMob>> onBeeDealDamageConsumers = new HashSet<>();
    BeeManager beeManager;

    public EnemyMobManager(BeeManager beeManager)  {
        this.beeManager = beeManager;

        ModTransfer.registerChannel("bss:bee_deal_damage", data -> {
            val uuid = data.readUUID();
            if (!mobs.containsKey(uuid)) return;

            val damage = data.readInt();
            val mob = mobs.get(uuid);

            mob.setHealth(mob.getHealth() - damage);
            if (mob.getHealth() <= 0)
                new ModTransfer()
                        .writeUUID(uuid)
                        .send("bss:defeat_mob");

            for (val consumer : onBeeDealDamageConsumers)
                consumer.accept(mob);
        });
    }

    public void onBeeDealDamage(Consumer<EnemyMob> consumer) {
        onBeeDealDamageConsumers.add(consumer);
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
