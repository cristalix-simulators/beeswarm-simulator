package org.matswuuu.hive.bee.ability;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.field.FieldManager;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.world.WorldManager;

import java.io.File;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public class AbilityManager implements InitializableManager {

    GsonManager gsonManager;
    WorldManager worldManager;
    FieldManager fieldManager;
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
        if (bee.getLastToken() > current - cooldown) return false;

        bee.setLastToken(current);
        return true;
    }

    public void createToken(Bee bee, User user, AbstractAbility.AbilityType type, Location location) {
        val pollenAbilities = bee.getAbilities().values().stream()
                .filter(a -> (a.getType() == type) || (a.getType() == AbstractAbility.AbilityType.OTHER))
                .toList();
        if (pollenAbilities.isEmpty()) return;

        val random = new Random();
        val ability = pollenAbilities.get(random.nextInt(pollenAbilities.size()));

        createToken(bee, user, ability, location);
    }

    public void createToken(Bee bee, User user, AbstractAbility ability, Location location) {
        ability.setTimeCreated(System.currentTimeMillis());
        new AdvancedModTransfer()
                .writeUUID(ability.getUuid())
                .writeString(worldManager.getWorldData(user.getPlayer().getWorld()).worldName())
                .writeItem(ability.getTexture())
                .writeUUID(bee.getUuid())
                .writeDouble(location.getX())
                .writeDouble(location.getY())
                .writeDouble(location.getZ())
                .send("bss:spawn_bee_token", user);

        tokenManager.add(ability, user.getUuid(), location);
    }

    @RepeatingTask(period = 20)
    public class TokenSpawner extends BukkitRunnable {

        @Override
        public void run() {
            for (val player : Bukkit.getOnlinePlayers()) {
                User user = player.getBungeePlayer();

                if (user.getTargetMobs().isEmpty()) {
                    val field = fieldManager.getField(player);
                    if (field == null) continue;

                    for (val bee : user.getBees().values()) {
                        if ((bee != null) && checkCooldown(bee, user))
                            createToken(bee, user, AbstractAbility.AbilityType.POLLEN,
                                    field.getRandomFlowerBlock().getBlock().getLocation());
                    }
                } else {
                    for (val bee : user.getBees().values()) {
                        if ((bee != null) && checkCooldown(bee, user))
                            createToken(bee, user, AbstractAbility.AbilityType.ATTACK, player.getLocation());
                    }
                }
            }
        }

    }

}
