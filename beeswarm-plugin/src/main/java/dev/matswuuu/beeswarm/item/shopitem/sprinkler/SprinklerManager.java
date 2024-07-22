package dev.matswuuu.beeswarm.item.shopitem.sprinkler;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.GameMode;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class SprinklerManager implements Listener {

    @Getter
    Map<Sprinkler, Map<UUID, List<SprinklerData>>> active = new HashMap<>();
    FieldService fieldService;

    public void place(User user) {
        var uuid = user.getId();
        var player = user.getPlayer();
        var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);

        if (sprinkler == null) {
            MessageUtil.sendMessage(user, "beeswarm.sprinkler.nosprinkler");
            return;
        }

        var block = player.getLocation().getBlock();
        var fb = fieldService.getFlowerBlock(block.getRelative(0, -1, 0));

        if (fb == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            return;
        }

        active.putIfAbsent(sprinkler, new HashMap<>());

        var sprinklers = active.get(sprinkler);
        sprinklers.putIfAbsent(uuid, new ArrayList<>());
        var list = sprinklers.get(uuid);

        for (var data : list) {
            var loc1 = data.block().getLocation();
            var loc2 = block.getLocation();

            if (loc1.getWorld().equals(loc2.getWorld()) && loc1.distanceSquared(loc2) < 49) {
                MessageUtil.sendMessage(user, "beeswarm.sprinkler.tooclose");
                return;
            }
        }

        if (list.size() == sprinkler.getCount())
            remove(sprinkler, list.getFirst(), user);

        var texture = Utils.getTexturedItemStack(sprinkler.getName());
        var entityLoc = block.getLocation().clone().subtract(0, 1, 0);
        var entity = (ArmorStand) fb.getLocation().getWorld().spawnEntity(entityLoc, EntityType.ARMOR_STAND);
        entity.setVisible(false);
        entity.setHelmet(texture);
        entity.setGravity(false);

        var field = fieldService.getField(fb);
        Objects.requireNonNull(field, "Field not found");

        var sprinklerUuid = UUID.randomUUID();
        new AdvancedModTransfer()
                .writeUUID(sprinklerUuid)
                .writeString(field.getWorld())
                .writeInt(sprinkler.getRate())
                .writeInt(block.getX())
                .writeInt(block.getY())
                .writeInt(block.getZ())
                .writeInt(sprinkler.getRadius())
                .send("bss:add_sprinkler", player);

        list.add(new SprinklerData(sprinklerUuid, block, entity));
    }

    private void remove(Sprinkler sprinkler, SprinklerData sprinklerData, User user) {
        var uuid = user.getId();
        var sprinklers = active.get(sprinkler).get(uuid);

        sprinklerData.entity().remove();
        sprinklers.remove(sprinklerData);

        new AdvancedModTransfer()
                .writeUUID(sprinklerData.uuid())
                .send("bss:remove_sprinkler", user);
    }

    public void removeAll(Sprinkler sprinkler, User user) {
        var map = active.get(sprinkler);
        var uuid = user.getId();
        if (!map.containsKey(uuid)) return;

        var list = new HashSet<>(map.get(uuid));
        for (var sprinklerData : list)
            remove(sprinkler, sprinklerData, user);

        map.remove(uuid);
    }

    @EventHandler
    public void onUserEquipsShopItem(UserEquipShopItemEvent event) {
        var item = event.getItem();
        if (!(item instanceof Sprinkler sprinkler)) return;

        var user = event.getGamePlayer();

        removeAll(sprinkler, user);
        user.getEquipment().put(Equipment.SPRINKLER, sprinkler);
    }

    @EventHandler
    public void onUserQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);
        if (sprinkler != null) removeAll(sprinkler, user);
    }

    @EventHandler
    public void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        var player = event.getPlayer();
        if (player.getGameMode() != GameMode.CREATIVE) event.setCancelled(true);
    }

}
