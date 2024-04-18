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
import org.matswuuu.utils.Utils;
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

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(300, TimeUnit.SECONDS)
            .build();

    @Inject
    public AmuletManager(UserManager userManager, ItemManager itemManager) {
        this.userManager = userManager;
        this.itemManager = itemManager;

        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "item/amulet"), new String[]{"json"}, true);
        for (val file : files)
            GsonUtility.loadCacheJson(file);

        ModTransfer.registerChannel("bss:amulet_confirm", (p, data) -> {
            User user = p.getBungeePlayer();
            val uuid = p.getUniqueId();
            val amulet = newAmuletsCache.getIfPresent(uuid);

            equipAmulet(data.readString(), amulet, user);
            newAmuletsCache.invalidate(uuid);
        });

        ModTransfer.registerChannel("bss:amulet_decline", (p, _) ->
                newAmuletsCache.invalidate(p.getUniqueId()));
    }

    public void createAmulet(String name, User user) {
        val jsonCache = GsonUtility.getJsonCache();
        val amulet = GsonUtility.getGson(jsonCache.get(name).getFirst(), Amulet.class);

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
        val amulets = user.getAmulets();
        val previousAmulet = amulets.get(amuletType);
        if (previousAmulet != null)
            updateStats(user, previousAmulet.getBuffs(), -1);

        updateStats(user, amulet.getBuffs(), 1);
        user.getAmulets().put(amuletType, amulet);

        val texture = Utils.getTexturedItemStack(amulet.getName());

        val player = user.getPlayer();
        new ModTransfer()
                .writeString(amuletType)
                .writeItem(texture)
                .send("bss:equip_amulet", player);

        Anime.killboardMessage(player, "beeswarm.amulet.playerquipedamulet");
    }

    private void updateStats(User user, Map<Stats, Double> buffs, int m) {
        val entries = buffs.entrySet();
        for (val e : entries)
            user.changeStats(e.getKey(), e.getValue() * m);
    }
}
