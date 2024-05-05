package org.matswuuu.structures.antaccessor;

import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.player.UserCollectPollenEvent;
import org.matswuuu.event.mob.EnemyMobAttackUserEvent;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.mob.enemymob.ant.Ant;
import org.matswuuu.mob.enemymob.ant.Lawnmower;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AntChallengeManager implements Listener {

    Map<int[], int[]> doors = new HashMap<>();
    Map<Integer, Map<JsonObject, Integer>> antPerRound = new HashMap<>();
    NavigableMap<Integer, String> rewards = new TreeMap<>();
    Map<UUID, AntChallengeInfoContainer> active = new HashMap<>();
    WorldsManager worldsManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;
    AmuletManager amuletManager;
    Field antField;

    @Inject
    public AntChallengeManager(WorldsManager worldsManager, ItemManager itemManager,
                               FieldManager fieldManager, EnemyMobManager enemyMobManager,
                               AmuletManager amuletManager) {
        this.worldsManager = worldsManager;
        this.itemManager = itemManager;
        this.fieldManager = fieldManager;
        this.enemyMobManager = enemyMobManager;
        this.amuletManager = amuletManager;
        this.antField = fieldManager.getField("ant");

        GsonUtility.loadCacheJson("mob/enemymob/ant.json");

        val configObject = GsonUtility.readJsonObject("challenge/ant/antChallenge.json");
        for (val j : configObject.get("waves").getAsJsonArray()) {
            val jsonObject = j.getAsJsonObject();
            val round = jsonObject.get("every").getAsInt();
            val ants = new HashMap<JsonObject, Integer>();

            for (val e : jsonObject.get("ants").getAsJsonObject().entrySet())
                ants.put(GsonUtility.getJsonCache().get(e.getKey()).getFirst(), e.getValue().getAsInt());

            antPerRound.put(round, ants);
        }

        for (val e : configObject.get("rewards").getAsJsonObject().entrySet())
            rewards.put(e.getValue().getAsInt(), e.getKey());

        for (val j : configObject.get("doors").getAsJsonArray()) {
            val obj = j.getAsJsonObject();

            val first = GsonUtility.getGson(obj.get("first").getAsJsonArray(), int[].class);
            val opposite = GsonUtility.getGson(obj.get("opposite").getAsJsonArray(), int[].class);

            doors.put(first, opposite);
        }

        UserModTransfer.registerUserChannel("bss:ant_end", this::end);
        UserModTransfer.registerUserChannel("bss:lawnmower_arrive", this::lawnmowerArrive);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val field = fieldManager.getField("ant");
        val pos1 = field.getPos1();
        val pos2 = field.getPos2();

        new UserModTransfer()
                .writeInt(pos1[0])
                .writeInt(pos1[2])
                .writeInt(pos2[0])
                .writeInt(pos2[2])
                .writeInt(pos1[1])
                .send("bss:ant_field_load", user);
    }

    @EventHandler
    public void onUserPressStructure(UserPressStructureEvent event) {
        val structure = event.getStructure();
        if (!(structure instanceof AntAccessor)) return;

        val user = event.getUser();
        val items = user.getItems();
        val antPass = itemManager.getItem("ant_pass");

        if (!items.containsKey(antPass)) {
            Utils.sendMessage(user, "beeswarm.antchallenge.notenoughpasses");
            return;
        }

        start(user);

        user.setCooldown(structure.getKey());
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        val user = event.getUser();
        val uuid = user.getUuid();
        val container = active.get(uuid);
        if (container == null) return;

        val pollen = event.getPollen();
        val collected = container.getCollected();
        val required = container.getRequired();

        if (collected + pollen >= required) {
            val newRound = container.getRound() + 1;
            val newRequired = required + 2_000;

            container.setRound(newRound);
            container.setRequired(newRequired);
            container.setCollected(0);

            startNewRound(user);
        } else
            container.setCollected((long) (collected + pollen));
    }

    @EventHandler
    public void onEnemyMobAttackUser(EnemyMobAttackUserEvent event) {
        val mob = event.getMob();
        if (!(mob instanceof Ant)) return;

        val user = event.getUser();
        val player = user.getPlayer();
        if (mob.getName().equals("fire_ant"))
            player.setFireTicks(20 * 3);
    }

    private void start(User user) {
        active.put(user.getUuid(), new AntChallengeInfoContainer());

        val player = user.getPlayer();
        val mid = antField.getMid().clone().add(0, 1, 0);
        player.teleport(mid);

        new UserModTransfer().send("bss:ant_start", player);
        startNewRound(user);
    }

    private void end(User user, UserModTransfer data) {
        val container = active.remove(user.getUuid());
        worldsManager.teleportToSpawn(user, "start");

        val score = container.getScore();
        val amulet = rewards.floorEntry(score).getValue();

        amuletManager.createAmulet(amulet, user);
    }

    private void startNewRound(User user) {
        val container = active.get(user.getUuid());
        val round = container.getRound();
        val required = container.getRequired();

        val random = new Random();
        val area = antField.getArea();
        val mobs = createAnts(round);
        user.getMobs().putAll(mobs);

        val outData = new UserModTransfer()
                .writeInt(round)
                .writeLong(required);

        for (val e : mobs.entrySet()) {
            val mob = e.getValue();

            val nbt = new NBTTagCompound();
            nbt.setString("beeswarm", mob.getName());
            val texture = ItemModifier
                    .modifier(new ItemStack(Material.STONE))
                    .nbt(nbt)
                    .get();

            val loc = area.get(random.nextInt(area.size()));
            outData.writeUUID(e.getKey())
                    .writeItem(texture)
                    .writeInt(loc.getX())
                    .writeInt(loc.getY() + 1)
                    .writeInt(loc.getZ())
                    .writeInt(mob.getMaxHealth())
                    .writeDouble(mob.getSpeed())
                    .writeFloat(mob.getWidth())
                    .writeFloat(mob.getHeight());

            enemyMobManager.addTargetMob(user, mob);
        }

        outData.send("bss:ant_new_round", user);

        if (!container.isLawnmowerAlive() && (round >= 8))
            spawnLawnmower(user);
    }

    private Map<UUID, Ant> createAnts(int round) {
        val ants = new HashMap<UUID, Ant>();

        for (val e : antPerRound.entrySet()) {
            if (round % e.getKey() != 0) continue;

            for (val e1 : e.getValue().entrySet())
                for (int i = 0; i < e1.getValue(); i++)
                    ants.put(UUID.randomUUID(), GsonUtility.getGson(e1.getKey(), Ant.class));
        }

        return ants;
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof Ant ant)) return;

        val user = event.getUser();
        val container = active.get(user.getUuid());
        container.setScore(container.getScore() + 1);

        user.getMobs().remove(ant.getUuid());
    }

    private void spawnLawnmower(User user) {
        val uuid = user.getUuid();
        val container = active.get(uuid);
        val lawnmower = GsonUtility.getGson(GsonUtility.getJsonCache().get("lawnmower").getFirst(), Lawnmower.class);
        val lawnmowerUuid = UUID.randomUUID();

        user.getMobs().put(lawnmowerUuid, lawnmower);
        container.setLawnmowerAlive(true);

        val texture = Utils.getTexturedItemStack(lawnmower.getName());
        val entryList = new ArrayList<>(doors.entrySet());
        val random = new Random();
        val doorsEntry = entryList.get(random.nextInt(doors.size()));
        val first = doorsEntry.getKey();
        val opposite = doorsEntry.getValue();

        int[] l1;
        int[] l2;
        if (random.nextBoolean()) {
            l1 = first;
            l2 = opposite;
        } else {
            l1 = opposite;
            l2 = first;
        }

        val baseSpeed = lawnmower.getSpeed();
        val speedMultiplier = container.getRound() / 15;

        new UserModTransfer()
                .writeUUID(lawnmowerUuid)
                .writeItem(texture)
                .writeDouble(baseSpeed + baseSpeed * speedMultiplier)
                .writeFloat(lawnmower.getWidth())
                .writeFloat(lawnmower.getHeight())
                .writeInt(l1[0])
                .writeInt(l1[1])
                .writeInt(l1[2])
                .writeInt(l2[0])
                .writeInt(l2[1])
                .writeInt(l2[2])
                .send("bss:spawn_lawnmower", user);
    }

    private void lawnmowerArrive(User user, UserModTransfer data) {
        val lawnmowerUuid = data.readUUID();
        user.getMobs().remove(lawnmowerUuid);

        val uuid = user.getUuid();
        if (!active.containsKey(uuid)) return;

        val container = active.get(uuid);

        container.setLawnmowerAlive(false);
        spawnLawnmower(user);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();

        active.remove(player.getUniqueId());
    }

    @RepeatingTask(period = 20)
    public class AntUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val e : new HashMap<>(active).entrySet()) {
                val container = e.getValue();
                new UserModTransfer()
                        .writeLong(container.getCollected())
                        .send("bss:ant_update", Bukkit.getPlayer(e.getKey()));
            }
        }

    }

}
