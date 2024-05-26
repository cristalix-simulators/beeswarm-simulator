package org.matswuuu.hive.bee;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.base.treat.Treat;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Utils;
import org.matswuuu.field.FieldManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@GsonDeserializer(clazz = Bee.class, files = {"beeType"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class BeeManager implements InitializableManager, JsonDeserializer<Bee> {

    @Getter
    TreeMap<Long, Integer> bondPerLevel = new TreeMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    WorldManager worldManager;
    UserManager userManager;
    FieldManager fieldManager;

    @Override
    public void initialize() {
        val jsonObject = GsonUtility.readJsonObject("hive/bond.json");
        var level = 2;
        for (val bond : jsonObject.get("bond").getAsJsonArray()) {
            bondPerLevel.put(bond.getAsLong(), level);
            level++;
        }
    }

    public Bee createBee(User user, int index, JsonElement json) {
        val bee = gsonManager.getGson(json, Bee.class);

        val bees = user.getBees();
        val previousBee = bees.get(index);
        if (previousBee != null)
            new AdvancedModTransfer()
                    .writeUUID(previousBee.getUuid())
                    .send("bss:remove_bee", user);

        bees.put(index, bee);
        createEntity(user, index, bee);

        worldManager.unlockWorldsGui(user);

        return bee;
    }

    private void createEntity(User user, int index, Bee bee) {
        val texture = Utils.getTexturedItemStack(bee.getName());

        new AdvancedModTransfer()
                .writeUUID(bee.getUuid())
                .writeInt(index)
                .writeInt(bee.getDamage())
                .writeItem(texture)
                .send("bss:create_bee", user);
    }

    public Bee getBee(User user, int index) {
        return user.getBees().get(index);
    }

    public Bee getBee(User user, String name) {
        return user.getBees().values().stream()
                .filter(b -> (b != null) && b.getName().equals(name))
                .findAny()
                .orElse(null);
    }

    public void feed(User user, Bee bee, Treat treat, int amount) {
        val favoriteTreats = bee.getColor().getFavoriteTreats();

        if (treat.getName().equals("star_treat")) giftBee(user, bee, true);

        long bond = favoriteTreats.contains(treat.getName()) ? 50 : treat.getBond();
        increaseBond(user, bee, bond * amount);
    }

    public void giftBee(User user, Bee bee, boolean gifted) {
        if (bee.isGifted() == gifted) return;
        val similar = user.getBees().values().stream()
                .anyMatch(b -> b.getName().equals(bee.getName()) && b.isGifted() == gifted);
        if (similar) return;

        bee.setGifted(gifted);
        userRepository.changeStats(user, bee.getGiftedBonus(), gifted ? 1 : -1);
    }

    public void increaseBond(User user, Bee bee, long b) {
        bee.setBond(bee.getBond() + b);
        val bond = bee.getBond();

        val floorEntry = bondPerLevel.floorEntry(bond);
        val previousLevel = bee.getLevel();
        if (floorEntry != null)
            bee.setLevel(floorEntry.getValue());

        val higherEntry = bondPerLevel.higherEntry(bond);
        if ((higherEntry != null) && (higherEntry.getKey() <= bond))
            bee.setLevel(higherEntry.getValue());

        val currentLevel = bee.getLevel();

        if (previousLevel != currentLevel) {
            for (int i = 1; i <= currentLevel; i++)
                userManager.complete(user, Quest.Requirement.RAISE_BEE_LEVEL,
                        Map.of(String.valueOf(i), 1.0));
        }

        bee.update();
    }

    public long getAverage(User user) {
        val bees = user.getBees();

        val beesAmount = bees.values().stream()
                .filter(Objects::nonNull)
                .count();

        var total = 0;
        for (val b : bees.values()) {
            if (b != null) total += b.getLevel();
        }

        return total / beesAmount;
    }

    private void gather(User user, Bee bee, FlowerBlock fb) {
        val pollen = bee.getGatherAmount() * user.getStats().get(Stats.BEE_POLLEN);
        userManager.collectPollen(user, fb, pollen);
    }

    public long countBees(User user) {
        return user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();
    }

    @Override
    public Bee deserialize(JsonElement json, Type type,
                           JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val color = Bee.Color.valueOf(jsonObject.get("color").getAsString());
        val rarity = Bee.Rarity.valueOf(jsonObject.get("rarity").getAsString());
        val gatherAmount = jsonObject.get("gatherAmount").getAsInt();
        val productionAmount = jsonObject.get("productionAmount").getAsInt();
        val damage = jsonObject.get("damage").getAsInt();
        val giftedBonus = GsonUtility.getBuffsMap(jsonObject.get("giftedBonus"));

        val abilities = new HashMap<String, AbstractAbility>();
        if (jsonObject.has("abilities")) {
            for (val j : jsonObject.get("abilities").getAsJsonArray()) {
                val pair = gsonManager.getCacheJson(j.getAsString());
                val ability = (AbstractAbility) gsonManager.getGson(pair.getFirst(), pair.getSecond());

                abilities.put(ability.getName(), ability);
            }
        }

        return new Bee(name, localizedName, color, rarity, abilities, giftedBonus,
                gatherAmount, productionAmount, damage);
    }

    @RepeatingTask(period = 20 * 3)
    public class Gather extends BukkitRunnable {

        @Override
        public void run() {
            val random = new Random();
            for (val player : Bukkit.getOnlinePlayers()) {
                val field = fieldManager.getField(player);
                if (field == null) continue;

                User user = player.getBungeePlayer();
                if (!user.getTargetMobs().isEmpty()) continue;

                for (val bee : user.getBees().values())
                    if (bee != null && random.nextBoolean()) gather(user, bee, field.getRandomFlowerBlock());
            }
        }

    }

}
