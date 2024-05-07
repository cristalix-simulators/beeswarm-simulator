package org.matswuuu.item.amulet;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.BeeSwarm;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class AmuletManager implements InitializableManager {

    Cache<UUID, Amulet> newAmuletsCache = CacheBuilder.newBuilder()
            .expireAfterWrite(300, TimeUnit.SECONDS)
            .build();
    UserManager userManager;
    ItemManager itemManager;

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "item/amulet"), new String[]{"json"}, true);
        for (val file : files)
            GsonUtility.loadCacheJson(file);

        UserModTransfer.registerUserChannel("bss:amulet_confirm", (u, data) -> {
            val uuid = u.getUuid();
            val amulet = newAmuletsCache.getIfPresent(uuid);

            equipAmulet(data.readString(), amulet, u);
            newAmuletsCache.invalidate(uuid);
        });

        UserModTransfer.registerUserChannel("bss:amulet_decline", (u, _) ->
                newAmuletsCache.invalidate(u.getUuid()));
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

        new UserModTransfer()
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
        if (previousAmulet != null)
            updateStats(user, previousAmulet.getBuffs(), -1);

        updateStats(user, amulet.getBuffs(), 1);
        user.getAmulets().put(amuletType, amulet);

        val texture = Utils.getTexturedItemStack(amulet.getName());

        new UserModTransfer()
                .writeString(amuletType)
                .writeItem(texture)
                .send("bss:equip_amulet", user);

        Utils.sendMessage(user, "beeswarm.amulet.playerquipedamulet");
    }

    private void updateStats(User user, Map<Stats, Double> buffs, int m) {
        for (val e : buffs.entrySet())
            user.changeStats(e.getKey(), e.getValue() * m);
    }

}
