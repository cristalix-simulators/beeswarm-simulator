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
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.matswuuu.BeeSwarm;
import org.matswuuu.events.mob.EnemyMobAttackPlayerEvent;
import org.matswuuu.events.mob.EnemyMobKillPlayerEvent;
import org.matswuuu.events.mob.PlayerDefeatEnemyMobEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.AbstractMob;
import org.matswuuu.mob.enemymob.event.EventMobManager;
import org.matswuuu.mob.enemymob.fieldmob.FieldMob;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager implements Listener {
    Map<String, JsonObject> mobTypes = new HashMap<>();
    WorldsManager worldsManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    EventMobManager eventMobManager;

    @Inject
    public EnemyMobManager(WorldsManager worldsManager, ItemManager itemManager,
                           FieldManager fieldManager, EventMobManager eventMobManager) {
        this.worldsManager = worldsManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.eventMobManager = eventMobManager;

        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "mob"), new String[]{"json"}, true);

        for (val file : files) {
            val jsonArray = (JsonArray) GsonUtility.getGsonArray(file);
            for (val j : jsonArray) {
                val obj = (JsonObject) j;
                mobTypes.put(obj.get("name").getAsString(), obj);
            }
        }
        ModTransfer.registerChannel("bss:mobattack_player", (p, data) -> {
            User user = p.getBungeePlayer();
            val uuid = data.readUUID();
            val mob = user.getMobs().getOrDefault(uuid, eventMobManager.getMob(uuid));

            p.damage(mob.getDamage());
            if (p.getHealth() < 2)
                new EnemyMobKillPlayerEvent(p, mob, uuid).callEvent();
            else
                new EnemyMobAttackPlayerEvent(p, mob, uuid).callEvent();
        });
        ModTransfer.registerChannel("bss:defeat_mob", (p, data) -> {
            User user = p.getBungeePlayer();
            val mob = user.getMobs().get(data.readUUID());

            new PlayerDefeatEnemyMobEvent(p, mob).callEvent();
        });
        ModTransfer.registerChannel("bss:despawn_mob", this::removeMob);
    }

    public JsonObject getMobJson(String name) {
        return mobTypes.get(name);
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

            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        }
    }

    private void removeMob(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val mobUuid = data.readUUID();

        user.getMobs().remove(mobUuid);
    }
}
