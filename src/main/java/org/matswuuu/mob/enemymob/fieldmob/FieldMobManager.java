package org.matswuuu.mob.enemymob.fieldmob;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.mob.EnemyMobKillUserEvent;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@GsonDeserializer(clazz = FieldMob.class, files = {"fieldMob"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class FieldMobManager implements InitializableManager, JsonDeserializer<FieldMob> {

    Set<JsonObject> mobTypes = new HashSet<>();
    GsonManager gsonManager;
    WorldManager worldManager;
    UserRepository userRepository;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;

    @Override
    public void initialize() {
        for (val j : GsonUtility.getGsonArray("mob/enemymob/fieldMob.json"))
            mobTypes.add(j.getAsJsonObject());

        AdvancedModTransfer.registerUserChannel("bss:mob_despawn", this::mobDespawn);
    }

    private void mobDespawn(User user, AdvancedModTransfer data) {
        val uuid = data.readUUID();
        if (!(user.getMobs().get(uuid) instanceof FieldMob fieldMob)) return;

        fieldMob.restore();
    }

    public Map<UUID, FieldMob> createMobs() {
        val mobs = new HashMap<UUID, FieldMob>();

        val fields = fieldManager.getFields().values();
        for (val json : mobTypes) {
            if (json.has("world")) {
                val mob = gsonManager.getGson(json, FieldMob.class);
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
                        val mob = gsonManager.getGson(json, FieldMob.class);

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
        new AdvancedModTransfer()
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

        new AdvancedModTransfer()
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
        user.changeHoneyAmount(fieldMob.getHoneyReward());

        val rewards = new HashSet<FieldMob.FieldMobItem>();
        val itemReward = fieldMob.getItemReward();
        val size = itemReward.size();
        for (int i = 0; i < size / 3 * 2; i++)
            rewards.add(itemReward.get());

        val random = new Random();
        val messageBuilder = new StringBuilder();
        for (val i : rewards) {
            val min = i.min();
            val max = i.max();
            val amount = min >= max ? max : random.nextInt(min, max);
            val item = itemManager.getItem(i.itemName());

            userRepository.changeItemAmount(user, item, amount);
            messageBuilder.append("\n§7")
                    .append(item.getLocalizedName())
                    .append(": §c")
                    .append(amount);
        }

        val component = new TranslatableComponent("beeswarm.mob.enemy.defeated");
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new BaseComponent[]{new TranslatableComponent(messageBuilder.toString())}));

        user.getPlayer().sendMessage(component);
    }

    @Override
    public FieldMob deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val health = jsonObject.get("health").getAsInt();
        val damage = jsonObject.get("damage").getAsInt();
        val despawnRadius = jsonObject.get("despawnRadius").getAsInt();
        val speed = jsonObject.get("speed").getAsDouble();
        val width = jsonObject.get("width").getAsFloat();
        val height = jsonObject.get("height").getAsFloat();
        val saveHealth = jsonObject.get("saveHealth").getAsBoolean();
        val respawnCooldown = jsonObject.get("respawnCooldown").getAsInt();
        val honeyReward = jsonObject.get("honeyReward").getAsInt();
        val battlePointsReward = jsonObject.get("battlePointsReward").getAsInt();

        val itemRewardBuilder = new ProbabilityMap.Builder<FieldMob.FieldMobItem>();
        for (val e : jsonObject.get("itemReward").getAsJsonObject().entrySet()) {
            val itemName = e.getKey();
            val obj = e.getValue().getAsJsonObject();
            val min = obj.get("min").getAsInt();
            val max = obj.get("max").getAsInt();
            val probability = obj.get("probability").getAsInt();

            itemRewardBuilder.put(probability, new FieldMob.FieldMobItem(itemName, min, max));
        }
        val itemReward = itemRewardBuilder.build();

        if (jsonObject.has("world")) {
            val world = worldManager.getWorldData(
                    jsonObject.get("world").getAsString()).getWorld();
            int[] pos1 = GsonUtility.getGson(jsonObject.get("pos1"), int[].class);
            int[] pos2 = GsonUtility.getGson(jsonObject.get("pos2"), int[].class);

            val loc1 = new Location(world, pos1[0], pos1[1], pos1[2]);
            val loc2 = new Location(world, pos2[0], pos2[1], pos2[2]);
            val spawnArea = Utils.getVolume(loc1, loc2);

            return new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                    width, height, saveHealth, respawnCooldown, honeyReward, battlePointsReward, itemReward, spawnArea);
        }

        return new FieldMob(name, localizedName, description, health, damage, despawnRadius, speed,
                width, height, saveHealth, respawnCooldown, honeyReward, battlePointsReward, itemReward);
    }

}
