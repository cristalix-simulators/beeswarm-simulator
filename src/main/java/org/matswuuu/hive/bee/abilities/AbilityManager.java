package org.matswuuu.hive.bee.abilities;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.BeeSwarm;
import org.matswuuu.token.TokenManager;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.utils.annotations.RepeatingTask;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
//todo: remade token collection with PlayerTokenCollectEvent
public class AbilityManager {
    Map<String, AbstractAbility> allAbilities = new HashMap<>();

    @Inject
    public AbilityManager() {
        val files = FileUtils.listFiles(new File(BeeSwarm.CONFIG_PATH, "hive/abilities"), new String[]{"json"}, true);

        for (val file : files) {
            List<AbstractAbility> gsonList = GsonUtility.getGsonList(file);
            for (val g : gsonList)
                allAbilities.put(g.getName(), g);
        }
    }

    private boolean checkCooldown(Bee bee, Player player) {
        val random = new Random();

        User user = player.getBungeePlayer();
        val rate = user.getStats().get(Stats.BEE_ABILITY_RATE);
        val randomTime = 30 + random.nextInt(10);
        val cooldown = randomTime * 1_000 - 30 * 1_000 * rate;

        val current = System.currentTimeMillis();
        if (bee.getLastToken() > current - cooldown) return true;

        bee.setLastToken(current);
        return false;
    }

    private void createPollenToken(Bee bee, Player player) {
        val random = new Random();
        val abilities = bee.getAbilities();
        val pollenAbilities = abilities.stream()
                .filter(a -> allAbilities.get(a).getType() == AbstractAbility.AbilityType.POLLEN)
                .toList();
        if (pollenAbilities.isEmpty()) return;

        val abilityName = pollenAbilities.get(random.nextInt(pollenAbilities.size()));
        val ability = allAbilities.get(abilityName);

        val uuid = UUID.randomUUID();
        new ModTransfer()
                .writeItem(ability.getTexture())
                .writeUUID(uuid)
                .writeUUID(bee.getUuid())
                .send("bss:create_bee_token", player);

    }

    @RepeatingTask(period = 20)
    public class PollenTokenSpawner extends BukkitRunnable {
        @Override
        public void run() {
            val onlinePlayers = Bukkit.getOnlinePlayers();
            for (val player : onlinePlayers) {
                val block = player.getLocation().clone().subtract(0, 1,0).getBlock();
                if (block.getType() != Material.WOOL) continue;

                User user = player.getBungeePlayer();
                val bees = user.getBees().values();

                for (val bee : bees) {
                    if (checkCooldown(bee, player)) continue;

                    createPollenToken(bee, player);
                }
            }
        }
    }
}
