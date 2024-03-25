package org.matswuuu.mob.enemymob.fieldmob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FieldMobManager implements Listener {
    @Inject
    public FieldMobManager() {
        ModTransfer.registerChannel("bss:mobattack_player", (p, data) ->
                attackPlayer(p, data.readUUID()));
        ModTransfer.registerChannel("bss:remove_mob", (p, data) ->
                removeMob(p, data.readUUID()));
    }

    public void removeMob(Player player, UUID uuid) {
        User user = player.getBungeePlayer();
        val mob = (FieldMob) user.getMobs().get(uuid);

        mob.setTimeCreated(0);
    }

    private void attackPlayer(Player player, UUID uuid) {
        User user = player.getBungeePlayer();
        val mob = (FieldMob) user.getMobs().get(uuid);

        player.damage(mob.getDamage());
        if (player.getHealth() < 2) {
            mob.setTimeCreated(0);

            new ModTransfer()
                    .writeUUID(uuid)
                    .send("bss:remove_field_mob", player);
        }
    }

    @EventHandler
    public void onPlayerEnemyMobSpawn(PlayerEnemyMobSpawnEvent event) {
        val mob = event.getMob();
        if (mob.getClass() != FieldMob.class) return;

        val player = event.getPlayer();
        val uuid = event.getMobUuid();
        val x = event.getX();
        val y = event.getY();
        val z = event.getZ();

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", mob.getName());
        val texture = ItemModifier
                .modifier(new ItemStack(Material.DIAMOND_BLOCK))
                .nbt(nbt)
                .get();

        new ModTransfer()
                .writeUUID(uuid)
                .writeItem(texture)
                .writeInt(x)
                .writeInt(y)
                .writeInt(z)
                .writeInt(mob.getMaxHealth())
                .writeInt(mob.getDespawnRadius())
                .writeDouble(mob.getSpeed())
                .writeFloat(mob.getWidth())
                .writeFloat(mob.getHeight())
                .send("bss:create_field_mob", player);
    }
}
