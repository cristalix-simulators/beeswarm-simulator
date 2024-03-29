package org.matswuuu.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.apache.commons.io.FileUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class AmuletManager {
    UserManager userManager;
    ItemManager itemManager;
    Map<String, JsonElement> amuletsTypes = new HashMap<>();

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(60, TimeUnit.SECONDS)
            .build();

    @Inject
    public AmuletManager(UserManager userManager, ItemManager itemManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;

        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "item/amulet"), new String[]{"json"}, true);

        for (val file : files) {
            val gsonList = GsonUtility.getGsonArray(file);
            for (val j : gsonList)
                amuletsTypes.put(j.getAsJsonObject().get("name").getAsString(), j);
        }

        ModTransfer.registerChannel("bss:amulet_confirm", (p, data) -> {
            val uuid = p.getUniqueId();
            val amulet = newAmuletsCache.getIfPresent(uuid);
            User user = p.getBungeePlayer();

            equipAmulet(data.readString(), amulet, user);
            newAmuletsCache.invalidate(uuid);
        });

        ModTransfer.registerChannel("bss:amulet_decline", (p, data) ->
                newAmuletsCache.invalidate(p.getUniqueId()));
    }

    public void createAmulet(String name, User user) {
        val amulet = GsonUtility.getGson(amuletsTypes.get(name), Amulet.class);

        val previousAmulet = user.getAmulets().get(amulet.getAmuletType());
        if (previousAmulet == null)
            equipAmulet(amulet.getAmuletType(), amulet, user);
        else
            confirmationAmulet(previousAmulet, amulet, user);

        new ModTransfer()
                .writeItem(new ItemStack(Material.STONE))
                .send("bss:create_amulet", user.getPlayer());
    }

    private void confirmationAmulet(Amulet previousAmulet, Amulet amulet, User user) {
        newAmuletsCache.put(user.getUuid(), amulet);

        val previousBuffs = getBuffsString(previousAmulet.getBuffs());
        val newBuffs = getBuffsString(amulet.getBuffs());

        new ModTransfer()
                .writeString(amulet.getAmuletType())
                .writeString(amulet.getLocalizedName())
                .writeString(previousBuffs)
                .writeString(newBuffs)
                .send("bss:amulet_menu", user.getPlayer());
    }

    private String getBuffsString(Map<Stats, Double> buffs) {
        val builder = new StringBuilder();
        val entries = buffs.entrySet();

        for (val b : entries)
            builder.append("§a")
                    .append(b.getKey().getName())
                    .append(" §c")
                    .append((int) (b.getValue() * 100))
                    .append("%\n");

        return builder.toString();
    }

    public void equipAmulet(String amuletType, Amulet amulet, User user) {
        val stats = user.getStats();
        val amulets = user.getAmulets();

        val previousAmulet = amulets.get(amuletType);
        if (previousAmulet != null)
            updateStats(stats, previousAmulet.getBuffs(), -1);

        updateStats(stats, amulet.getBuffs(), 1);
        user.getAmulets().put(amuletType, amulet);

        Anime.killboardMessage(user.getPlayer(), "§aВы экипировали новый амулет!");
    }

    private void updateStats(Map<Stats, Double> stats, Map<Stats, Double> buffs, int m) {
        val entries = buffs.entrySet();
        for (val e : entries)
            stats.merge(e.getKey(), e.getValue() * m, Double::sum);
    }
}
