package org.matswuuu.mob.enemymob;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.matswuuu.BeeSwarm;
import org.matswuuu.field.FieldManager;
import org.matswuuu.mob.AbstractMob;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;

import java.io.File;
import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager implements Listener {
    Map<String, JsonObject> mobTypes = new HashMap<>();
    WorldsManager worldsManager;
    FieldManager fieldManager;

    @Inject
    public EnemyMobManager(WorldsManager worldsManager, FieldManager fieldManager) {
        this.worldsManager = worldsManager;
        this.fieldManager = fieldManager;

        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "mob"), new String[]{"json"}, true);

        for (val file : files) {
            val jsonArray = (JsonArray) GsonUtility.getGsonArray(file);
            for (val j : jsonArray) {
                val obj = (JsonObject) j;
                mobTypes.put(obj.get("name").getAsString(), obj);
            }
        }
    }

    public List<FieldMob> createMobs() {
        val mobs = new ArrayList<FieldMob>();

        val fields = fieldManager.getFields().values();
        val entries = mobTypes.entrySet();

        for (val e : entries) {
            val mobName = e.getKey();
            val json = e.getValue();

            val type = AbstractMob.MobType.valueOf(
                    json.get("type").getAsString());
            if (type.isForEveryone()) continue;

            if (type == AbstractMob.MobType.FIELD) {
                if (json.has("world")) {
                    val mob = GsonUtility.getGson(mobTypes.get(mobName), FieldMob.class);
                    mobs.add(mob);
                } else {
                    val fieldMobs = fields.stream()
                            .filter(f -> f.getMobs().contains(mobName))
                            .toList();
                    for (val f : fieldMobs) {
                        val mob = GsonUtility.getGson(mobTypes.get(mobName), FieldMob.class);
                        // todo: fix bug with duplicate mobs
                        mob.setSpawnArea(f.getArea().stream()
                                .map(fb -> fb.getBlock().getLocation())
                                .toList());
                        mobs.add(mob);
                    }
                }
            }
        }

        return mobs;
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        val playerHealth = player.getHealth();
        val damage = event.getFinalDamage();
        if (playerHealth - damage <= 2) {
            event.setCancelled(true);

            User user = player.getBungeePlayer();
            user.setPollen(0);

            val world = worldsManager.getWorld("start").getWorld();

            worldsManager.teleportToSpawn(player, world);
            player.setHealth(20);
        } else
            event.setCancelled(false);
    }
}
