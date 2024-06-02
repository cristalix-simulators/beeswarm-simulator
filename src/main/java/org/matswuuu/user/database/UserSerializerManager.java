package org.matswuuu.user.database;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.event.user.UserEquipPassiveAbilityEvent;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.item.base.egg.EggManager;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.invoice.subscription.Subscription;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.User;
import org.matswuuu.user.badge.Badge;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.utils.Pair;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.UUID;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class UserSerializerManager implements Manager, JsonSerializer<User>, JsonDeserializer<User> {

    ItemManager itemManager;
    BeeManager beeManager;
    EggManager eggManager;
    AmuletManager amuletManager;
    EnemyMobManager enemyMobManager;
    BadgeManager badgeManager;

    public User createUser(UUID uuid) {
        val user = new User(uuid);

        val bees = user.getBees();
        for (int i = 0; i < 25; i++)
            bees.put(i, null);

        user.getMobs().putAll(enemyMobManager.createMobs());
        user.getBadges().putAll(badgeManager.createBadges());

        return user;
    }

    public JsonElement serialize(User user, Type type,
                                 JsonSerializationContext context) {
        val jsonObject = new JsonObject();

        jsonObject.addProperty("pollen", user.getPollen());
        jsonObject.addProperty("honey", user.getHoney());
        jsonObject.addProperty("battlePoints", user.getBattlePoints());
        jsonObject.addProperty("secondsPlayed", user.getSecondsPlayed());
        jsonObject.add("blenderItem", GlobalSerializers.toJsonTree(user.getBlenderItem()));

        val subscriptions = new JsonArray();
        for (val k : user.getSubscriptions().keySet())
            subscriptions.add(k);
        jsonObject.add("subscriptions", subscriptions);

        val equipment = new JsonArray();
        for (val v : user.getEquipment().values())
            equipment.add(v.getName());
        jsonObject.add("equipment", equipment);

        val bees = new JsonObject();
        for (val e : user.getBees().entrySet()) {
            bees.add(e.getKey().toString(), GlobalSerializers.toJsonTree(e.getValue()));
        }
        jsonObject.add("bees", bees);

        val amulets = new JsonArray();
        for (val v : user.getAmulets().values())
            amulets.add(GlobalSerializers.toJsonTree(v));
        jsonObject.add("amulets", amulets);

        val items = new JsonObject();
        for (val e : user.getItems().entrySet())
            items.addProperty(e.getKey().getName(), e.getValue());
        jsonObject.add("items", items);

        val cooldowns = new JsonObject();
        for (val e : user.getCooldowns().entrySet())
            cooldowns.addProperty(e.getKey(), e.getValue());
        jsonObject.add("cooldowns", cooldowns);

        val mobs = new JsonArray();
        for (val v : user.getMobs().values())
            mobs.add(GlobalSerializers.toJsonTree(v, EnemyMob.class));
        jsonObject.add("mobs", mobs);

        val quests = new JsonObject();
        for (val e : user.getQuests().entrySet()) {
            val pair = e.getValue();
            val obj = new JsonObject();
            obj.addProperty("amount", pair.getFirst());
            obj.add("quest", GlobalSerializers.toJsonTree(pair.getSecond()));

            quests.add(e.getKey(), obj);
        }
        jsonObject.add("quests", quests);

        val badges = new JsonObject();
        for (val e : user.getBadges().entrySet())
            badges.add(e.getKey(), GlobalSerializers.toJsonTree(e.getValue()));
        jsonObject.add("badges", badges);

        return jsonObject;
    }

    public User deserialize(JsonElement json, Type type,
                            JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val uuid = UUID.fromString(jsonObject.get("id").getAsString());
        val user = new User(uuid);

        user.setPollen(jsonObject.get("pollen").getAsDouble());
        user.setHoney(jsonObject.get("honey").getAsDouble());
        user.setBattlePoints(jsonObject.get("battlePoints").getAsInt());
        user.setSecondsPlayed(jsonObject.get("secondsPlayed").getAsLong());
        user.setBlenderItem(GlobalSerializers.fromJson(
                jsonObject.get("blenderItem"), BlenderItem.class));

        val subscriptions = user.getSubscriptions();
        for (val v : jsonObject.get("subscriptions").getAsJsonArray()) {
            val subscription = GlobalSerializers.fromJson(v, Subscription.class);
            new UserEquipPassiveAbilityEvent(user, subscription).callEvent();

            subscriptions.put(subscription.getName(), subscription);
        }

        for (val v : jsonObject.get("equipment").getAsJsonArray()) {
            val item = (AbstractShopItem) itemManager.getItem(v.getAsString());
            new UserEquipShopItemEvent(user, item).callEvent();
        }

        val bees = user.getBees();
        for (val e : jsonObject.get("bees").getAsJsonObject().entrySet()) {
            val index = Integer.parseInt(e.getKey());
            val value = e.getValue();
            if (value.isJsonObject()) {
                val obj = value.getAsJsonObject();
                val name = obj.get("name").getAsString();

                val typeObj = eggManager.getJsonType(name);
                val bee = beeManager.createBee(user, index, typeObj);

                val bond = obj.get("bond").getAsLong();
                val gifted = obj.get("gifted").getAsBoolean();
                beeManager.increaseBond(user, bee, bond);
                beeManager.giftBee(user, bee, gifted);
            } else {
                bees.put(index, null);
            }
        }

        val amulets = user.getAmulets();
        for (val j : jsonObject.get("amulets").getAsJsonArray()) {
            val amulet = GlobalSerializers.fromJson(j, Amulet.class);
            amuletManager.equipAmulet(amulet.getAmuletType(), amulet, user);

            amulets.put(amulet.getAmuletType(), amulet);
        }

        val items = user.getItems();
        for (val e : jsonObject.get("items").getAsJsonObject().entrySet())
            items.put(itemManager.getItem(e.getKey()), e.getValue().getAsInt());

        Map<String, Long> cooldowns = GlobalSerializers.fromJson(jsonObject.get("cooldowns"),
                new TypeToken<Map<String, Long>>(){}.getType());
        user.getCooldowns().putAll(cooldowns);

        val mobs = user.getMobs();
        for (val j : jsonObject.get("mobs").getAsJsonArray()) {
            val mob = GlobalSerializers.fromJson(j, EnemyMob.class);
            mobs.put(mob.getUuid(), mob);
        }

        val quests = user.getQuests();
        for (val e : jsonObject.get("quests").getAsJsonObject().entrySet()) {
            val obj = e.getValue().getAsJsonObject();
            val amount = obj.get("amount").getAsInt();
            val quest = GlobalSerializers.fromJson(obj.get("quest"), Quest.class);

            quests.put(e.getKey(), new Pair<>(amount, quest));
        }

        val badges = user.getBadges();
        for (val e : jsonObject.get("badges").getAsJsonObject().entrySet())
            badges.put(e.getKey(), GlobalSerializers.fromJson(e.getValue(), Badge.class));

        return user;
    }

}
