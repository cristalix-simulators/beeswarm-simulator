package org.matswuuu.mob.enemymob.fieldmob;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.apache.commons.io.FileUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.BeeSwarm;
import org.matswuuu.events.mob.EnemyMobKillPlayerEvent;
import org.matswuuu.events.mob.PlayerDefeatEnemyMobEvent;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.mob.AbstractMob;
import org.matswuuu.shop.Shop;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobManager implements Listener {
    Set<JsonObject> mobTypes = new HashSet<>();
    ItemManager itemManager;
    FieldManager fieldManager;

    @Inject
    public FieldMobManager(ItemManager itemManager, FieldManager fieldManager) {
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;

        for (val j : GsonUtility.getGsonArray("mob/enemymob/fieldMob.json"))
            mobTypes.add(j.getAsJsonObject());

        ModTransfer.registerChannel("bss:mob_despawn", this::mobDespawn);
    }

    private void mobDespawn(Player player, ModTransfer data) {
        User user = player.getBungeePlayer();
        val uuid = data.readUUID();
        if (!(user.getMobs().get(uuid) instanceof FieldMob fieldMob)) return;

        val health = data.readInt();

        fieldMob.setTimeCreated(0);
        fieldMob.setAlive(false);
        fieldMob.setHealth(fieldMob.isSaveHealth() ? health : fieldMob.getMaxHealth());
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
    private void onEnemyMobKillPlayerEvent(EnemyMobKillPlayerEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        fieldMob.setTimeCreated(0);
        fieldMob.setAlive(false);

        val player = event.getPlayer();
        new ModTransfer()
                .writeUUID(fieldMob.getUuid())
                .send("bss:remove_field_mob", player);
    }

    @EventHandler
    public void onPlayerEnemyMobSpawn(PlayerEnemyMobSpawnEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val player = event.getPlayer();
        val x = event.getX();
        val y = event.getY();
        val z = event.getZ();

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", fieldMob.getName());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.DIAMOND_BLOCK))
                .nbt(nbt)
                .get();

        new ModTransfer()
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
                .send("bss:create_field_mob", player);
    }

    @EventHandler
    private void onPlayerDefeatEnemyMob(PlayerDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        user.addBattlePoints(fieldMob.getBattlePointsReward());
        user.changeHoneyAmount(fieldMob.getHoneyReward());

        for (val e : fieldMob.getItemReward().entrySet())
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());
    }
}
