package dev.matswuuu.beeswarm.structures.antaccessor;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.event.user.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.mob.EnemyMobAttackUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.mob.enemymob.ant.Ant;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AntChallengeManager extends BukkitRunnable implements Listener {

    Map<int[], int[]> doors = new HashMap<>();
    Map<Integer, Map<JsonObject, Integer>> antPerRound = new HashMap<>();
    NavigableMap<Integer, String> rewards = new TreeMap<>();
    Map<UUID, AntChallengeInfoContainer> active = new HashMap<>();
//    GsonManager gsonManager;
    UserDataService userDataService;
    BeeSwarmWorldService beeSwarmWorldService;
    FieldService fieldService;
//    EnemyMobManager enemyMobManager;
//    AmuletManager amuletManager;

    public void initialize() {
//        gsonManager.loadCacheJson("mob/enemymob/ant.json", Ant.class);
//
//        var configObject = GsonUtility.readJsonObject("challenge/ant/antChallenge.json");
//        for (var j : configObject.get("waves").getAsJsonArray()) {
//            var jsonObject = j.getAsJsonObject();
//            var round = jsonObject.get("every").getAsInt();
//            var ants = new HashMap<JsonObject, Integer>();
//
//            for (var e : jsonObject.get("ants").getAsJsonObject().entrySet())
//                ants.put(gsonManager.getCacheJson(e.getKey()).getFirst(), e.getValue().getAsInt());
//
//            antPerRound.put(round, ants);
//        }
//
//        for (var e : configObject.get("rewards").getAsJsonObject().entrySet())
//            rewards.put(e.getValue().getAsInt(), e.getKey());
//
//        for (var j : configObject.get("doors").getAsJsonArray()) {
//            var obj = j.getAsJsonObject();
//
//            var first = GsonUtility.getGson(obj.get("first").getAsJsonArray(), int[].class);
//            var opposite = GsonUtility.getGson(obj.get("opposite").getAsJsonArray(), int[].class);
//
//            doors.put(first, opposite);
//        }
    }

    @Override
    public void run() {
        var antField = fieldService.getField("ant");
        var aabb = antField.getBb();
//        var area = new AxisAlignedBB(aabb.getMin(), aabb.getMax()).addMaxX(15);
//
//        for (var e : new HashMap<>(active).entrySet()) {
//            var player = Bukkit.getPlayer(e.getKey());
//            User user = player.getBungeePlayer();
//            var container = e.getValue();
//
//            if (!area.contains(player.getLocation()) || container.isEnded()) end(user);
//
//            new AdvancedModTransfer()
//                    .writeLong(container.getCollected())
//                    .send("bss:ant_update", player);
//        }
    }

    @EventHandler
    public void onUserCollectPollen(UserCollectPollenEvent event) {
        var user = event.getGamePlayer();
        var uuid = user.getId();
        var container = active.get(uuid);
        if (container == null) return;

        var pollen = event.getPollen();
        var collected = container.getCollected();
        var required = container.getRequired();

        if (collected + pollen >= required) {
            var newRound = container.getRound() + 1;
            var newRequired = required + 2_000;

            container.setRound(newRound);
            container.setRequired(newRequired);
            container.setCollected(0);

            startNewRound(user);
        } else container.setCollected((long) (collected + pollen));
    }

    @EventHandler
    public void onEnemyMobAttackUser(EnemyMobAttackUserEvent event) {
        var mob = event.getMob();
        if (!(mob instanceof Ant)) return;

        var user = event.getGamePlayer();
        var player = user.getPlayer();
        if (mob.getName().equals("fire_ant")) player.setFireTicks(20 * 3);
    }

    public void start(User user) {
        active.put(user.getId(), new AntChallengeInfoContainer());

        var player = user.getPlayer();
        var antField = fieldService.getField("ant");
        var mid = fieldService.getMid(antField).clone().add(0, 1, 0);
        player.teleport(mid);

//        new AdvancedModTransfer().send("bss:ant_start", player);
        startNewRound(user);
    }

    private void end(User user) {
//        new AdvancedModTransfer().send("bss:ant_time_end", user);

        var container = active.remove(user.getId());
        beeSwarmWorldService.teleportToSpawn(user, "start");

        var score = container.getScore();
        var amulet = rewards.floorEntry(score).getValue();

//        amuletManager.createAmulet(amulet, user);
    }

    private void startNewRound(User user) {
        var container = active.get(user.getId());
        var round = container.getRound();
        var required = container.getRequired();

        var random = new Random();
        var antField = fieldService.getField("ant");
        var area = antField.getArea();
        var mobs = createAnts(round);
//
//        var outData = new AdvancedModTransfer()
//                .writeInt(round)
//                .writeLong(required);
//
//        for (var e : mobs.entrySet()) {
//            var mob = e.getValue();
//            var loc = area.get(random.nextInt(area.size())).getLocation();
//
//            outData.writeUUID(e.getKey())
//                    .writeItem(Utils.getProfileSkull("enemy/" + mob.getName()))
//                    .writeInt(loc.getBlockX())
//                    .writeInt(loc.getBlockY() + 1)
//                    .writeInt(loc.getBlockZ())
//                    .writeInt(mob.getMaxHealth())
//                    .writeDouble(mob.getSpeed())
//                    .writeFloat(mob.getWidth())
//                    .writeFloat(mob.getHeight());
//
////            enemyMobManager.addTargetMob(user, mob);
//        }
//
//        outData.send("bss:ant_new_round", user);

        if (!container.isLawnmowerAlive() && (round >= 8))
            spawnLawnmower(user);
    }

    private Map<UUID, Ant> createAnts(int round) {
        var ants = new HashMap<UUID, Ant>();

//        for (var e : antPerRound.entrySet()) {
//            if (round % e.getKey() != 0) continue;
//
//            for (var e1 : e.getValue().entrySet())
//                for (int i = 0; i < e1.getValue(); i++) {
//                    var ant = gsonManager.getGson(e1.getKey(), Ant.class);
//                    ants.put(ant.getUuid(), ant);
//                }
//        }

        return ants;
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof Ant)) return;

        var user = event.getGamePlayer();
        var container = active.get(user.getId());
        if (container != null) container.setScore(container.getScore() + 1);
    }

    private void spawnLawnmower(User user) {
//        var uuid = user.getId();
//        var container = active.get(uuid);
//        var lawnmower = gsonManager.getGson(gsonManager.getCacheJson("lawnmower").getFirst(), Lawnmower.class);
//
//        container.setLawnmowerAlive(true);
//
//        var texture = Utils.getTexturedItemStack(lawnmower.getName());
//        var entryList = new ArrayList<>(doors.entrySet());
//        var random = new Random();
//        var doorsEntry = entryList.get(random.nextInt(doors.size()));
//        var first = doorsEntry.getKey();
//        var opposite = doorsEntry.getValue();
//
//        int[] l1;
//        int[] l2;
//        if (random.nextBoolean()) {
//            l1 = first;
//            l2 = opposite;
//        } else {
//            l1 = opposite;
//            l2 = first;
//        }
//
//        var baseSpeed = lawnmower.getSpeed();
//        var speedMultiplier = container.getRound() / 15;
//
//        new AdvancedModTransfer()
//                .writeItem(texture)
//                .writeDouble(baseSpeed + baseSpeed * speedMultiplier)
//                .writeFloat(lawnmower.getWidth())
//                .writeFloat(lawnmower.getHeight())
//                .writeInt(l1[0])
//                .writeInt(l1[1])
//                .writeInt(l1[2])
//                .writeInt(l2[0])
//                .writeInt(l2[1])
//                .writeInt(l2[2])
//                .send("bss:spawn_lawnmower", user);
    }

//    private void lawnmowerArrive(Player player, AdvancedModTransfer data) {
//        var user = userDataService.getUser(player);
//        var uuid = user.getId();
//        if (!active.containsKey(uuid)) return;
//
//        var container = active.get(uuid);
//
//        container.setLawnmowerAlive(false);
//        spawnLawnmower(user);
//    }

    @EventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        active.remove(user.getId());
    }

    public Ant deserialize(JsonElement json, Type type,
                           JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();
        var maxHealth = jsonObject.get("health").getAsInt();
        var damage = jsonObject.get("damage").getAsInt();
        var speed = jsonObject.get("speed").getAsDouble();
        var width = jsonObject.get("width").getAsFloat();
        var height = jsonObject.get("height").getAsFloat();
        var scale = jsonObject.get("scale").getAsDouble();

        return new Ant(name, localizedName, description, maxHealth, damage,
                speed, width, height, scale);
    }

}
