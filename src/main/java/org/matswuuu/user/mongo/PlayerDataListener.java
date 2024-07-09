package org.matswuuu.user.mongo;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.diamondden.api.AsyncPlayerJoinEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.matswuuu.badge.BadgeService;
import org.matswuuu.badge.data.BadgeType;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.event.user.UserEquipPassiveAbilityEvent;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.hive.slot.SlotService;
import org.matswuuu.item.amulet.AmuletService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.data.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerDataListener implements Listener {

    private static final long DEFAULT_TIMEOUT = Duration.ofMinutes(5).toMillis();

    UserDataService userDataService;
    UserRepository userRepository;
    BeeService beeService;
    SlotService slotService;
    BadgeService badgeService;
    AmuletService amuletService;

    @EventHandler
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        userDataService.findById(uuid)
                .thenAccept(user -> {
                    var timeout = user.getTimeout();
                    if (timeout > 0 && timeout > System.currentTimeMillis() - DEFAULT_TIMEOUT) {
                        throw new RuntimeException("Player " + user.getId() + " data was not loaded");
                    } else {
                        initializeUser(user);

                        userDataService.addUser(user);
                        event.allow();
                    }
                })
                .exceptionally(e -> {
                    player.sendMessage(new TranslatableComponent("beeswarm.data.notloaded"));
                    event.disconnect("");

                    log.warn("Could not load data for {}({})", player.getName(), uuid, e);
                    return null;
                });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);

        user.setTimeout(System.currentTimeMillis());
        userDataService.save(user);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var user = userDataService.getUser(player);
        if (user == null) return;

        user.setTimeout(0);
        userDataService.save(user);
        userDataService.removeUser(user);
    }

    private void initializeUser(User user) {
        for (var subscription : user.getSubscriptions().values())
            new UserEquipPassiveAbilityEvent(user, subscription).callEvent();

        for (var item : user.getEquipment().values())
            new UserEquipShopItemEvent(user, item).callEvent();

        var bees = user.getBees();
        for (int i = 0; i < bees.size(); i++) {
            var bee = bees.get(i);
            slotService.getSlotData(bee, i).send("bss:create_slot", user);
            beeService.giftBee(user, bee, bee.isGifted());
        }

        for (var amulet : user.getAmulets().values())
            amuletService.equipAmulet(amulet, user);

        for (var badgeData : user.getBadges().values()) {
            if (badgeData.getType() != BadgeType.CADET) {
                var badge = badgeService.getBadge(badgeData.getName());
                var ordinal = badgeData.getType().ordinal() - 1;
                userRepository.changeStats(user,
                        badge.getBuff(), badge.getBuffValues().get(ordinal));
            }
        }

    }

}