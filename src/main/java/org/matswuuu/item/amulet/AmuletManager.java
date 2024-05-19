package org.matswuuu.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.item.shopitem.armor.ArmorManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.io.File;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;

@GsonDeserializer(clazz = Amulet.class, files = {"moonAmulet", "antChallenge", "kingBeetle", "shellAmulet", "starAmulet"})
@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class AmuletManager implements InitializableManager, JsonDeserializer<Amulet> {

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();
    GsonManager gsonManager;
    ArmorManager armorManager;

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarmPlugin.CONFIG_PATH, "amulet"), new String[]{"json"}, true);
        for (val file : files)
            gsonManager.loadCacheJson(file);

        AdvancedModTransfer.registerUserChannel("bss:amulet_confirm", (u, data) -> {
            val uuid = u.getUuid();
            val amulet = newAmuletsCache.getIfPresent(uuid);

            equipAmulet(data.readString(), amulet, u);
            newAmuletsCache.invalidate(uuid);
        });

        AdvancedModTransfer.registerPlayerChannel("bss:amulet_decline", (p, _) ->
                newAmuletsCache.invalidate(p.getUniqueId()));
    }

    public void createAmulet(String name, User user) {
        val json = gsonManager.getCacheJson(name).getFirst();
        val amulet = gsonManager.getGson(json, Amulet.class);

        val amuletType = amulet.getAmuletType();
        val previousAmulet = user.getAmulets().get(amuletType);

        if (previousAmulet == null)
            equipAmulet(amuletType, amulet, user);
        else
            confirmAmulet(previousAmulet, amulet, user);
    }

    private void confirmAmulet(Amulet previousAmulet, Amulet amulet, User user) {
        newAmuletsCache.put(user.getUuid(), amulet);

        val previousBuffs = getBuffsString(previousAmulet.getBuffs());
        val newBuffs = getBuffsString(amulet.getBuffs());

        new AdvancedModTransfer()
                .writeString(amulet.getAmuletType())
                .writeString(amulet.getLocalizedName())
                .writeString(previousBuffs)
                .writeString(newBuffs)
                .send("bss:amulet_menu", user);
    }

    private String getBuffsString(Map<Stats, Double> buffs) {
        val builder = new StringBuilder();
        for (val b : buffs.entrySet())
            builder.append("§a")
                    .append(b.getKey().getName())
                    .append(" §c")
                    .append((int) (b.getValue() * 100))
                    .append("%\n");

        return builder.toString();
    }

    public void equipAmulet(String amuletType, Amulet amulet, User user) {
        val amulets = user.getAmulets();
        val previousAmulet = amulets.get(amuletType);
        if (previousAmulet != null) {
            val buffs = previousAmulet.getBuffs();
            updateStats(user, buffs, -1);
            armorManager.removePassive(user, amulet);
        }

        updateStats(user, amulet.getBuffs(), 1);
        user.getAmulets().put(amuletType, amulet);

        val texture = Utils.getTexturedItemStack(amulet.getName());

        new AdvancedModTransfer()
                .writeString(amuletType)
                .writeItem(texture)
                .send("bss:equip_amulet", user);

        MessageUtil.sendMessage(user, "beeswarm.amulet.playerquipedamulet");

        armorManager.addPassive(user, amulet);
    }

    private void updateStats(User user, Map<Stats, Double> buffs, int m) {
        for (val e : buffs.entrySet())
            user.changeStats(e.getKey(), e.getValue() * m);
    }

    public Map<Stats, Double> deserializeBuffs(JsonElement json, int amount) {
        val jsonObject = json.getAsJsonObject();
        val originalList =  new ArrayList<>(jsonObject.entrySet().stream().toList());
        Collections.shuffle(originalList);

        amount = amount == 0 ? originalList.size() / 2 : amount;
        val random = new Random();
        val map = new EnumMap<Stats, Double>(Stats.class);

        int i = 0;
        while (i < amount) {
            val e = originalList.get(i);
            val stats = Stats.valueOf(e.getKey());
            val obj = e.getValue().getAsJsonObject();
            val min = obj.get("min").getAsDouble();
            val max = obj.get("max").getAsDouble();

            val value = min >= max ? max : Math.round(random.nextDouble(min, max) * 100.0) / 100.0;
            map.put(stats, value);

            i++;
        }

        return map;
    }

    @Override
    public Amulet deserialize(JsonElement json, Type type,
                              JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val amuletType = jsonObject.get("type").getAsString();

        val buffs = new EnumMap<Stats, Double>(Stats.class);
        if (jsonObject.has("guaranteedBuffs")) {
            buffs.putAll(deserializeBuffs(jsonObject.get("guaranteedBuffs"), 0));
            buffs.putAll(deserializeBuffs(jsonObject.get("possibleBuffs"), 0));
        } else {
            val buffsAmount = jsonObject.get("buffsAmount").getAsInt();
            buffs.putAll(deserializeBuffs(jsonObject.get("buffs"), buffsAmount));
        }

        return new Amulet(name, localizedName, description, amuletType, buffs);
    }

}
