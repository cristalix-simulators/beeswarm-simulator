package org.matswuuu.mob.enemymob.fieldmob;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.mob.EnemyMobKillUserEvent;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;

import java.util.*;
import java.util.stream.Collectors;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobManager implements Listener {

    Set<JsonObject> mobTypes = new HashSet<>();
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    @Inject
    public FieldMobManager(ItemManager itemManager, FieldManager fieldManager,
                           EnemyMobManager enemyMobManager) {
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.enemyMobManager = enemyMobManager;

        for (val j : GsonUtility.getGsonArray("mob/enemymob/fieldMob.json"))
            mobTypes.add(j.getAsJsonObject());

        UserModTransfer.registerUserChannel("bss:mob_despawn", this::mobDespawn);
    }

    private void mobDespawn(User user, UserModTransfer data) {
        val uuid = data.readUUID();
        if (!(user.getMobs().get(uuid) instanceof FieldMob fieldMob)) return;

        fieldMob.restore();
    }

    public Map<UUID, FieldMob> createMobs() {
        val mobs = new HashMap<UUID, FieldMob>();

        val fields = fieldManager.getFields().values();
        for (val json : mobTypes) {
            if (json.has("world")) {
                val mob = GsonUtility.getGson(json, FieldMob.class);
                mobs.put(mob.getUuid(), mob);
            } else {
                val name = json.get("name").getAsString();
                val fieldMobs = fields.stream()
                        .filter(f -> f.getMobs().contains(name))
                        .collect(Collectors.toMap(f -> f,
                                f -> f.getMobs().stream().filter(m -> m.equals(name)).count()));

                for (val e : fieldMobs.entrySet()) {
                    val field = e.getKey();
                    val amount = e.getValue();

                    for (int i = 0; i < amount; i++) {
                        val mob = GsonUtility.getGson(json, FieldMob.class);

                        mob.setSpawnArea(field.getArea().stream()
                                .map(fb -> fb.getBlock().getLocation())
                                .toList());

                        mobs.put(mob.getUuid(), mob);
                    }
                }
            }
        }

        return mobs;
    }

    @EventHandler
    private void onEnemyMobKillUserEvent(EnemyMobKillUserEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        fieldMob.restore();

        val user = event.getUser();
        new UserModTransfer()
                .writeUUID(fieldMob.getUuid())
                .send("bss:remove_field_mob", user);
    }

    @EventHandler
    public void onUserEnemyMobSpawn(UserEnemyMobSpawnEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val user = event.getUser();
        val x = event.getX();
        val y = event.getY();
        val z = event.getZ();
        val texture = Utils.getTexturedItemStack(fieldMob.getName());

        enemyMobManager.addTargetMob(user, fieldMob);

        new UserModTransfer()
                .writeUUID(fieldMob.getUuid())
                .writeItem(texture)
                .writeInt(x)
                .writeInt(y)
                .writeInt(z)
                .writeInt(fieldMob.getMaxHealth())
                .writeInt(fieldMob.getDespawnRadius())
                .writeDouble(fieldMob.getSpeed())
                .writeFloat(fieldMob.getWidth())
                .writeFloat(fieldMob.getHeight())
                .send("bss:create_field_mob", user);
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val user = event.getUser();

        user.addBattlePoints(fieldMob.getBattlePointsReward());
        user.changeHoneyAmount(fieldMob.getHoneyReward());

        for (val e : fieldMob.getItemReward().entrySet())
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());
    }

}
