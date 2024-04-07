package org.matswuuu.item.special.cloud;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.events.item.PlayerActivateUsableItemEvent;
import org.matswuuu.events.mob.PlayerIntersectsEntityBBEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.special.microconverter.MicroConverter;
import org.matswuuu.structures.converter.InstantConverterManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class CloudManager implements Listener {
    FieldManager fieldManager;
    Set<UUID> clouds = new HashSet<>();

    @EventHandler
    public void onPlayerActivateUsableItem(PlayerActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof CloudVial cloudVial)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        val loc = player.getLocation().clone().subtract(0, 1, 0);
        val field = fieldManager.getField(loc.getBlock());
        if (field == null) {
            Anime.killboardMessage(player, "beeswarm.field.notification");
            return;
        }

        spawnCloud(player, field);

        user.changeItemAmount(cloudVial, -1);
    }

    @EventHandler
    public void onPlayerIntersectEntityBB(PlayerIntersectsEntityBBEvent event) {
        val uuid = event.getMobUuid();
        if (!clouds.contains(uuid)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        user.changeStats(Stats.POLLEN, event.isIntersects() ? 0.25 : -0.25);
    }

    private void spawnCloud(Player player, Field field) {
        val uuid = UUID.randomUUID();
        clouds.add(uuid);

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", "invisible");
        val texture = ItemModifier
                .modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .get();

        val b = field.getRandomFlowerBlock().getBlock();
        val outData = new ModTransfer()
                .writeUUID(uuid)
                .writeItem(texture)
                .writeInt(300)
                .writeInt(b.getY());

        for (int i = 0; i < 5; i++) {
            val block = field.getRandomFlowerBlock().getBlock();

            outData.writeInt(block.getX())
                    .writeInt(block.getZ());
        }

        outData.send("bss:create_cloud", player);
    }
}
