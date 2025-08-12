package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import dev.matswuuu.sprukkit.util.PlayerUtil;
import dev.matswuuu.sprukkit.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.minecraft.server.v1_12_R1.EntityItemFrame;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityMetadata;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntity;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.DoubleStream;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotService {

    List<Location> hiveBlocks = new ArrayList<>();
    GameWorldService gameWorldService;

    @NonFinal
    World world;

    public int getIndex(Block block) {
        if (block == null) return -1;

        var x = block.getX();
        var y = block.getY();
        var z = block.getZ();
        for (var i = 0; i < hiveBlocks.size(); i++) {
            var loc = hiveBlocks.get(i);
            if (x == loc.getX() && y == loc.getY() && z == loc.getZ()) return i;
        }
        return -1;
    }

    public Location getHiveSlot(int beeIndex) {
        return hiveBlocks.get(beeIndex);
    }

    @PostConstruct
    public void init() {
        var startWorld = gameWorldService.getGameWorld(WorldName.START);
        world = startWorld.getWorld();
        var slotsPoints = gameWorldService.getPoints(startWorld, "hiveslot");

        for (var point : slotsPoints) {
            var v3 = point.getV3();
            var yaw = Float.parseFloat(point.getTag()) + 180;
            var location = new Location(world, v3.getX(), v3.getY(), v3.getZ(), yaw, 0);

            var block = location.getBlock();
            block.setType(Material.BARRIER);
            hiveBlocks.add(location);
        }

        hiveBlocks.sort(Comparator.comparingDouble(Location::getY));
    }

    @GenericEventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        var block = event.getBlock();
        event.setCancelled(getIndex(block) != -1);
    }

    @GenericEventHandler
    public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        if (!player.getWorld().equals(world)) return;

        var user = GamePlayerUtil.getGamePlayer(player);
        for (int i = 0; i < user.getBees().size(); i++)
            updateSlot(user, i);
    }

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var args = hiveBlocks.stream().flatMapToDouble(location ->
                        DoubleStream.of(location.getX(), location.getY(), location.getZ())
                )
                .boxed()
                .toArray();
        ModTransferManager.get().send(
                MessageChannel.HIVE_SLOTS_LOAD, event.getPlayer(), args);
    }

    public void updateSlot(User gamePlayer, int index) {
        var location = hiveBlocks.get(index);

        var entity = new EntityItemFrame(WorldUtil.getNMSWorld(world));
        entity.id = -index * 322;
        entity.setLocation(location.getX(), location.getY(), location.getZ(),
                location.getYaw() + 180, 0);

        var bee = gamePlayer.getBees().get(index);
        var name = bee == null ? "empty" : bee.getBeeType().getName();
        var nbt = bee != null && bee.isGifted() ?
                name + "-gifted-hive-slot" : name + "-hive-slot";
        var texture = Utils.getTexturedItemStack(nbt);
        entity.setItem(CraftItemStack.asNMSCopy(texture));

        if (bee != null) {
            ModTransferManager.get().send(MessageChannel.BEE_UPDATE, gamePlayer,
                    index, bee.getBond(), bee.isGifted());
        }

        if (location.getWorld().equals(gamePlayer.getPlayer().getWorld())) {
            PlayerUtil.sendPacket(gamePlayer,
                    new PacketPlayOutSpawnEntity(entity, 71),
                    new PacketPlayOutEntityMetadata(entity.id, entity.getDataWatcher(), true)
            );
            ModTransferManager.get().send(MessageChannel.HIVE_SLOT_UPDATE,
                    gamePlayer, index, entity.id);
        }
    }

    public void updateSlot(User gamePlayer, Bee bee) {
        var beeIndex = gamePlayer.getBees().indexOf(bee);
        updateSlot(gamePlayer, beeIndex);
    }

    public void createNewSlot(User user, int index) {
        user.getBees().add(index, null);
        updateSlot(user, index);
    }

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK ||
                event.getHand() != EquipmentSlot.HAND) return;

        var index = getIndex(event.getClickedBlock());
        if (index == -1) return;

        var user = GamePlayerUtil.getGamePlayer(event.getPlayer());
        if (user.getBees().size() - 1 < index) {
            I18n.sendTranslatableMessage(user, I18N.BEESWARM_BEE_SLOT_CAN_EXPAND);
        }
    }

}
