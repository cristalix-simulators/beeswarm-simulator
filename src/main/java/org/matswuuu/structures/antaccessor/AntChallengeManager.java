package org.matswuuu.structures.antaccessor;

import com.google.gson.*;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import dev.matswuuu.util.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.user.UserCollectPollenEvent;
import org.matswuuu.event.mob.EnemyMobAttackUserEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.mob.enemymob.ant.Ant;
import org.matswuuu.mob.enemymob.ant.Lawnmower;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.test.UserDataService;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;

import java.lang.reflect.Type;
import java.util.*;

@RepeatingTask(period = 20)
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class AntChallengeManager extends BukkitRunnable implements InitializableManager, JsonDeserializer<Ant> {

    Map<int[], int[]> doors = new HashMap<>();
    Map<Integer, Map<JsonObject, Integer>> antPerRound = new HashMap<>();
    NavigableMap<Integer, String> rewards = new TreeMap<>();
    Map<UUID, AntChallengeInfoContainer> active = new HashMap<>();
    GsonManager gsonManager;
    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    FieldService fieldService;
    EnemyMobManager enemyMobManager;
    AmuletManager amuletManager;

    @Override
    public void initialize() {
        gsonManager.loadCacheJson("mob/enemymob/ant.json", Ant.class);

        val configObject = GsonUtility.readJsonObject("challenge/ant/antChallenge.json");
        for (val j : configObject.get("waves").getAsJsonArray()) {
            val jsonObject = j.getAsJsonObject();
            val round = jsonObject.get("every").getAsInt();
            val ants = new HashMap<JsonObject, Integer>();

            for (val e : jsonObject.get("ants").getAsJsonObject().entrySet())
                ants.put(gsonManager.getCacheJson(e.getKey()).getFirst(), e.getValue().getAsInt());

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
    }

    @Override
    public void run() {
        val antField = fieldService.getField("ant");
        val aabb = antField.getAabb();
        val area = new AxisAlignedBB(aabb.getMin(), aabb.getMax()).addMaxX(15);

        for (val e : new HashMap<>(active).entrySet()) {
            val player = Bukkit.getPlayer(e.getKey());
            User user = player.getBungeePlayer();
            val container = e.getValue();

            if (!area.contains(player.getLocation()) || container.isEnded()) end(user);

            new AdvancedModTransfer()
                    .writeLong(container.getCollected())
                    .send("bss:ant_update", player);
        }
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        val user = event.getUser();
        val uuid = user.getId();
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
        } else container.setCollected((long) (collected + pollen));
    }

    @EventHandler
    public void onEnemyMobAttackUser(EnemyMobAttackUserEvent event) {
        val mob = event.getMob();
        if (!(mob instanceof Ant)) return;

        val user = event.getUser();
        val player = user.getPlayer();
        if (mob.getName().equals("fire_ant")) player.setFireTicks(20 * 3);
    }

    public void start(User user) {
        active.put(user.getId(), new AntChallengeInfoContainer());

        val player = user.getPlayer();
        val antField = fieldService.getField("ant");
        val mid = fieldService.getMid(antField).clone().add(0, 1, 0);
        player.teleport(mid);

        new AdvancedModTransfer().send("bss:ant_start", player);
        startNewRound(user);
    }

    private void end(User user) {
        new AdvancedModTransfer().send("bss:ant_time_end", user);

        val container = active.remove(user.getId());
        beeSwarmWorldService.teleportToSpawn(user, "start");

        val score = container.getScore();
        val amulet = rewards.floorEntry(score).getValue();

        amuletManager.createAmulet(amulet, user);
    }

    private void startNewRound(User user) {
        val container = active.get(user.getId());
        val round = container.getRound();
        val required = container.getRequired();

        val random = new Random();
        val antField = fieldService.getField("ant");
        val area = antField.getArea();
        val mobs = createAnts(round);

        val outData = new AdvancedModTransfer()
                .writeInt(round)
                .writeLong(required);

        for (val e : mobs.entrySet()) {
            val mob = e.getValue();
            val loc = area.get(random.nextInt(area.size())).getLocation();

            outData.writeUUID(e.getKey())
                    .writeItem(Utils.getProfileSkull("enemy/" + mob.getName()))
                    .writeInt(loc.getBlockX())
                    .writeInt(loc.getBlockY() + 1)
                    .writeInt(loc.getBlockZ())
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
                for (int i = 0; i < e1.getValue(); i++) {
                    val ant = gsonManager.getGson(e1.getKey(), Ant.class);
                    ants.put(ant.getUuid(), ant);
                }
        }

        return ants;
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof Ant)) return;

        val user = event.getUser();
        val container = active.get(user.getId());
        if (container != null) container.setScore(container.getScore() + 1);
    }

    private void spawnLawnmower(User user) {
        val uuid = user.getId();
        val container = active.get(uuid);
        val lawnmower = gsonManager.getGson(gsonManager.getCacheJson("lawnmower").getFirst(), Lawnmower.class);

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

        new AdvancedModTransfer()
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

    private void lawnmowerArrive(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        val uuid = user.getId();
        if (!active.containsKey(uuid)) return;

        val container = active.get(uuid);

        container.setLawnmowerAlive(false);
        spawnLawnmower(user);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        val user = event.getUser();
        val uuid = user.getId();

        active.remove(uuid);
    }

    @Override
    public Ant deserialize(JsonElement json, Type type,
                           JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val maxHealth = jsonObject.get("health").getAsInt();
        val damage = jsonObject.get("damage").getAsInt();
        val speed = jsonObject.get("speed").getAsDouble();
        val width = jsonObject.get("width").getAsFloat();
        val height = jsonObject.get("height").getAsFloat();
        val scale = jsonObject.get("scale").getAsDouble();

        return new Ant(name, localizedName, description, maxHealth, damage,
                speed, width, height, scale);
    }

}
