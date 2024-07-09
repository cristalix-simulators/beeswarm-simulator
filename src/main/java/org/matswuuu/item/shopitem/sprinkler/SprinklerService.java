package org.matswuuu.item.shopitem.sprinkler;

import dev.matswuuu.util.AdvancedModTransfer;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.GameMode;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.user.data.Equipment;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.user.data.User;
import org.matswuuu.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class SprinklerService implements Listener {

    Map<Sprinkler, Map<UUID, List<SprinklerData>>> active = new HashMap<>();
    FieldService fieldService;
    List<Sprinkler> sprinklers;

    @PostConstruct
    public void init() {
        for (var s : sprinklers)
            active.put(s, new HashMap<>());
    }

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

        var user = event.getUser();

        removeAll(sprinkler, user);
        user.getEquipment().put(Equipment.SPRINKLER, sprinkler);
    }

    @EventHandler
    public void onUserQuit(UserQuitEvent event) {
        var user = event.getUser();

        var sprinkler = (Sprinkler) user.getEquipment().get(Equipment.SPRINKLER);
        if (sprinkler != null)
            removeAll(sprinkler, user);
    }

    @EventHandler
    public void onPlayerArmorStandManipulate(PlayerArmorStandManipulateEvent event) {
        var player = event.getPlayer();
        if (player.getGameMode() != GameMode.CREATIVE) event.setCancelled(true);
    }

    @FieldDefaults(level = AccessLevel.PRIVATE)
    public class SprinklerExecutor extends BukkitRunnable {

        final SortedMap<Integer, Sprinkler> rateMap = new TreeMap<>();
        int tick = 1;

        public SprinklerExecutor() {
            for (var s : active.keySet())
                rateMap.put(s.getRate(), s);
        }

        @Override
        public void run() {
            for (var e : rateMap.entrySet()) {
                var k = e.getKey();
                var v = e.getValue();

                if (tick % k == 0) execute(v);
            }

            tick++;
            if (tick == rateMap.lastKey()) tick = 1;
        }

        private void execute(Sprinkler sprinkler) {
            for (var list : active.get(sprinkler).values()) {
                for (var sprinklerData : list) {
                    var radius = sprinkler.getRadius();
                    var mid = sprinklerData.block().getLocation().getBlock();
                    var loc1 = mid.getRelative(radius, -1, radius).getLocation();
                    var loc2 = mid.getRelative(-radius, -1, -radius).getLocation();

                    for (var l : Utils.getVolume(loc1, loc2)) {
                        var fb = fieldService.getFlowerBlock(l.getBlock());
                        if (fb != null) fb.increase();
                    }
                }
            }
        }

    }

}
