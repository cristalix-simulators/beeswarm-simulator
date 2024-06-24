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
import org.matswuuu.hive.SlotManager;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.item.amulet.AmuletManager;
import org.matswuuu.item.base.egg.EggService;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.invoice.subscription.Subscription;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.badge.Badge;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.user.badge.BadgeType;
import org.matswuuu.utils.Pair;
import ru.cristalix.core.GlobalSerializers;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.UUID;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class UserSerializerManager implements Manager, JsonSerializer<User>, JsonDeserializer<User> {

    ItemService itemService;
    EggService eggService;
    UserRepository userRepository;
    AmuletManager amuletManager;
    EnemyMobManager enemyMobManager;
    BadgeManager badgeManager;
    BeeService beeService;
    SlotManager slotManager;

    public User createUser(UUID uuid) {
        val user = new User(uuid);

        val kitStart = Map.of("scooper", 1, "pouch", 1, "basic_egg", 1);
        for (val e : kitStart.entrySet()) {
            val item = itemService.getItem(e.getKey());
            userRepository.changeItemAmount(user, item, e.getValue());

            if (item instanceof AbstractShopItem shopItem)
                new UserEquipShopItemEvent(user, shopItem).callEvent();
        }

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
        jsonObject.addProperty("guideIndex", user.getGuideIndex() == -1 ? -1 : 0);

        val singleItemsPurchased = new JsonObject();
        for (val e : user.getLimitedItemsPurchased().entrySet())
            singleItemsPurchased.addProperty(e.getKey(), e.getValue());
        jsonObject.add("limitedItemsPurchased", singleItemsPurchased);

        val subscriptions = new JsonArray();
        for (val k : user.getSubscriptions().keySet())
            subscriptions.add(k);
        jsonObject.add("subscriptions", subscriptions);

        val equipment = new JsonArray();
        for (val v : user.getEquipment().values())
            equipment.add(v.getName());
        jsonObject.add("equipment", equipment);

        val bees = new JsonArray();
        for (val e : user.getBees().entrySet())
            bees.add(GlobalSerializers.toJsonTree(e.getValue()));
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
        user.setGuideIndex(jsonObject.get("guideIndex").getAsInt());
        user.getLimitedItemsPurchased().putAll(
                GlobalSerializers.fromJson(
                        jsonObject.get("limitedItemsPurchased"), new TypeToken<Map<String, Integer>>(){}.getType())
        );

        val subscriptions = user.getSubscriptions();
        for (val v : jsonObject.get("subscriptions").getAsJsonArray()) {
            val subscription = GlobalSerializers.fromJson(v, Subscription.class);
            new UserEquipPassiveAbilityEvent(user, subscription).callEvent();

            subscriptions.put(subscription.getName(), subscription);
        }

        for (val v : jsonObject.get("equipment").getAsJsonArray()) {
            val item = (AbstractShopItem) itemService.getItem(v.getAsString());
            new UserEquipShopItemEvent(user, item).callEvent();
        }
//
//        val bees = user.getBees();
//        val jsonBees = jsonObject.get("bees").getAsJsonArray();
//        for (int i = 0; i < jsonBees.size(); i++) {
//            val j = jsonBees.get(i);
//            if (j.isJsonObject()) {
//                val obj = j.getAsJsonObject();
//                val name = obj.get("name").getAsString();
//
//                val typeObj = eggService.getBeeType(name);
//                val bee = slotManager.createBee(user, i, typeObj);
//
//                val bond = obj.get("bond").getAsLong();
//                val gifted = obj.get("gifted").getAsBoolean();
//                beeService.increaseBond(user, bee, bond);
//                beeService.giftBee(user, bee, gifted);
//            } else {
//                bees.put(i, null);
//            }
//        }

        for (val j : jsonObject.get("amulets").getAsJsonArray()) {
            val amulet = GlobalSerializers.fromJson(j, Amulet.class);
            amuletManager.equipAmulet(amulet, user);
        }

        val items = user.getItems();
        for (val e : jsonObject.get("items").getAsJsonObject().entrySet())
            items.put(itemService.getItem(e.getKey()), e.getValue().getAsInt());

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
        for (val e : jsonObject.get("badges").getAsJsonObject().entrySet()) {
            val badge = GlobalSerializers.fromJson(e.getValue(), Badge.class);
            if (badge.getType() != BadgeType.CADET) {
                val ordinal = badge.getType().ordinal() - 1;
                userRepository.changeStats(user,
                        badge.getBuff(), badge.getBuffValues()[ordinal]);
            }

            badges.put(e.getKey(), badge);
        }

        return user;
    }

}
