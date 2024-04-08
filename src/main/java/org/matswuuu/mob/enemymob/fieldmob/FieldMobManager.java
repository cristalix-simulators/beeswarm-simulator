package org.matswuuu.mob.enemymob.fieldmob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.events.mob.EnemyMobKillPlayerEvent;
import org.matswuuu.events.mob.PlayerDefeatEnemyMobEvent;
import org.matswuuu.events.mob.PlayerEnemyMobSpawnEvent;
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.Manager;
import ru.cristalix.core.item.ItemModifier;
import ru.cristalix.wada.util.ModTransfer;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class FieldMobManager implements Listener {
    ItemManager itemManager;

    @EventHandler
    private void onEnemyMobKillPlayerEvent(EnemyMobKillPlayerEvent event) {
        val mob = event.getMob();
        if (!(mob instanceof FieldMob fieldMob)) return;

        fieldMob.setTimeCreated(0);

        val mUuid = event.getMobUuid();
        val player = event.getPlayer();
        new ModTransfer()
                .writeUUID(mUuid)
                .send("bss:remove_field_mob", player);
    }

    @EventHandler
    public void onPlayerEnemyMobSpawn(PlayerEnemyMobSpawnEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val player = event.getPlayer();
        val uuid = event.getMobUuid();
        val x = event.getX();
        val y = event.getY();
        val z = event.getZ();

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", fieldMob.getName());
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
                .writeInt(fieldMob.getMaxHealth())
                .writeInt(fieldMob.getDespawnRadius())
                .writeDouble(fieldMob.getSpeed())
                .writeFloat(fieldMob.getWidth())
                .writeFloat(fieldMob.getHeight())
                .send("bss:create_field_mob", player);
    }

    @EventHandler
    private void onPlayerDefeatEnemyMob(PlayerDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof FieldMob fieldMob)) return;

        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        user.addBattlePoints(fieldMob.getBattlePointsReward());
        user.changeHoneyAmount(fieldMob.getHoneyReward());

        val entries = fieldMob.getItemReward().entrySet();
        for (val e : entries)
            user.changeItemAmount(itemManager.getItem(e.getKey()), e.getValue());
    }
}
