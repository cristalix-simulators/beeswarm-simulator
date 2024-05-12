package org.matswuuu.hive.bee.abilities;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.io.File;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class AbilityManager implements InitializableManager {

    GsonManager gsonManager;
    TokenManager tokenManager;

    @Override
    public void initialize() {
        val files = FileUtils.listFiles(new File(BeeSwarmPlugin.CONFIG_PATH, "hive/abilities"), new String[]{"json"}, true);
        for (val f : files)
            gsonManager.loadCacheJson(f);
    }

    private boolean checkCooldown(Bee bee, User user) {
        val rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
        val random = new Random();
        val randomTime = 30 + random.nextInt(10);
        val cooldown = randomTime * 1_000 - 30 * 1_000 * rate;

        val current = System.currentTimeMillis();
        if (bee.getLastToken() > current - cooldown) return true;

        bee.setLastToken(current);
        return false;
    }

    public void createPollenToken(Bee bee, User user) {
        val pollenAbilities = bee.getAbilities().values().stream()
                .filter(a -> a.getType() == AbstractAbility.AbilityType.POLLEN)
                .toList();
        if (pollenAbilities.isEmpty()) return;

        val random = new Random();
        val ability = pollenAbilities.get(random.nextInt(pollenAbilities.size()));

        createToken(bee, user, ability);
    }

    public void createToken(Bee bee, User user, AbstractAbility ability) {
        new AdvancedModTransfer()
                .writeUUID(ability.getUuid())
                .writeString(user.getPlayer().getWorld().getName())
                .writeItem(ability.getTexture())
                .writeUUID(bee.getUuid())
                .send("bss:spawn_bee_token", user);

        tokenManager.add(ability);
    }

    @RepeatingTask(period = 20)
    public class PollenTokenSpawner extends BukkitRunnable {

        @Override
        public void run() {
            for (val player : Bukkit.getOnlinePlayers()) {
                val block = player.getLocation().clone().subtract(0, 1,0).getBlock();
                if (block.getType() != Material.WOOL) continue;

                User user = player.getBungeePlayer();
                for (val bee : user.getBees().values()) {
                    if ((bee == null) || checkCooldown(bee, user)) continue;

                    createPollenToken(bee, user);
                }
            }
        }

    }

}
