package org.matswuuu.user;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.diamondden.api.AsyncPlayerJoinEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.bear.quest.QuestManager;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.user.UserCollectPollenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.ItemManager;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.WorldManager;
import org.matswuuu.user.badge.BadgeManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.RepeatingTask;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.*;

import static org.matswuuu.bear.quest.Quest.Requirement.*;

@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class UserManager implements InitializableManager {

    BeeSwarmPlugin beeSwarm;
    WorldManager worldManager;
    ItemManager itemManager;
    FieldManager fieldManager;
    EnemyMobManager enemyMobManager;
    BadgeManager badgeManager;
    QuestManager questManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:loaded", (p, _) ->
                AdvancedModTransfer.removePlayerFromQueue(p));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPlayerJoin(AsyncPlayerJoinEvent event) {
        val player = event.getPlayer();

        AdvancedModTransfer.addPlayerToQueue(player);

        val user = new User(player.getUniqueId());

        val bees = user.getBees();
        for (int i = 0; i < 25; i++)
            bees.put(i, null);

        user.getMobs().putAll(enemyMobManager.createMobs());
        badgeManager.createAllBadges(user);

        player.setBungeePlayer(user);

        //todo: remove later
        itemManager.getItems(AbstractItem.class).forEach(v ->
                user.getItems().put(v, new Random().nextInt((100)) + 10));

        val service = IPermissionService.get();
        service.getPermissionContext(player.getUniqueId()).thenAccept(context -> {
            Bukkit.getScheduler().runTask(beeSwarm, () -> {
                context.setPermissions(List.of("*"));

//                Bukkit.getScheduler().runTaskLater(beeSwarm, () -> {
//                    for (int i = 0; i < 50; i++) {
//                        Bukkit.dispatchCommand(player, "createbee matswuuu photon");
//                    }
//                }, 40);
            });
        });

        event.allow();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();

        val attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(100);
        player.setHealth(100);

        worldManager.teleportToSpawn(player, "start");

        User user = player.getBungeePlayer();
        val items = user.getItems();
        val outData = new AdvancedModTransfer();

        for (val e : items.entrySet()) {
            val item = e.getKey();
            if (item instanceof InventoryItem)
                outData.writeString(item.getName())
                        .writeInt(itemManager.getIndex(item))
                        .writeString(item.getLocalizedName())
                        .writeString(item.getDescription())
                        .writeString(item.getClass().getSimpleName())
                        .writeBoolean(item instanceof UsableItem)
                        .writeBoolean(item instanceof RepeatableUsableItem)
                        .writeInt(items.get(item));
        }

        outData.send("bss:add_items", user);
    }

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        val user = event.getUser();
        val mob = event.getMob();
        val battlePoints = mob.getBattlePoints();
        user.setBattlePoints(user.getBattlePoints() + battlePoints);

        complete(user, ADD_BATTLEPOINT, Map.of("", (double) battlePoints));
        complete(user, Quest.Requirement.KILL_MOB, Map.of(mob.getName(), 1.0));
    }

    public void complete(User user, Quest.Requirement requirement, Map<String, Double> map) {
        badgeManager.complete(user, requirement, map);
        questManager.complete(user, requirement, map);
    }

    public double multiplyCritical(User user, double base) {
        val random = new Random();
        val stats = user.getStats();

        if (random.nextInt(100) <= stats.get(Stats.CRITICAL_CHANCE))
            base *= stats.get(Stats.CRITICAL_POWER);
        if (random.nextInt(100) <= stats.get(Stats.SUPER_CRITICAL_CHANCE))
            base += base * stats.get(Stats.SUPER_CRITICAL_POWER);

        return base;
    }

    public void addPollen(User user, FlowerBlock fb, double collected) {
        val hasSubscription = user.getSubscriptions().contains("double_pollen");
        if (hasSubscription) collected *= 2;

        collected = multiplyCritical(user, collected);
        val fbColor = fb.getColor();
        val stats = user.getStats();

        Stats colorPollen;
        Stats instantColorPollen;
        Quest.Requirement fieldRequirementColorPollen;
        Quest.Requirement requirementColorPollen;
        switch (fbColor) {
            case RED -> {
                colorPollen = Stats.RED_POLLEN;
                instantColorPollen = Stats.INSTANT_RED_CONVERSION;
                fieldRequirementColorPollen = COLLECT_RED_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_RED_POLLEN;
            }
            case BLUE -> {
                colorPollen = Stats.BLUE_POLLEN;
                instantColorPollen = Stats.INSTANT_BLUE_CONVERSION;
                fieldRequirementColorPollen = COLLECT_BLUE_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_BLUE_POLLEN;
            }
            case WHITE -> {
                colorPollen = Stats.WHITE_POLLEN;
                instantColorPollen = Stats.INSTANT_WHITE_CONVERSION;
                fieldRequirementColorPollen = COLLECT_WHITE_POLLEN_FROM_FIELD;
                requirementColorPollen = COLLECT_WHITE_POLLEN;
            }
            default -> throw new RuntimeException();
        }

        val field = fieldManager.getField(fb);
        if (field == null) return;

        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();
        if (amount < field.getBeesRequired()) {
            worldManager.teleportToSpawn(user, "start");
            return;
        }

        val fieldBoostPercent = field.getBoostPercent().get(user.getUuid());
        val percent = fieldBoostPercent == null ? 1 : fieldBoostPercent + 1;

        var pollen = (collected + fb.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * percent;
        val userPollen = user.getPollen();
        val userCapacity = user.getCapacity();
        if (userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return;
        }

        new UserCollectPollenEvent(user, fb, pollen).callEvent();

        val fieldName = field.getName();
        complete(user, fieldRequirementColorPollen, Map.of(fieldName, pollen));
        complete(user, COLLECT_ANY_POLLEN_FROM_FIELD, Map.of(fieldName, pollen));
        complete(user, COLLECT_ANY_POLLEN, Map.of("", pollen));
        complete(user, requirementColorPollen, Map.of("", pollen));

        if (fb.isInfinitive()) {
            user.changeHoneyAmount((long) pollen);
            return;
        }

        double honey = 0;
        if (fb.getGoo() != 0) {
            honey += pollen * (0.4 + stats.get(Stats.GOO));

            complete(user, COLLECT_GOO_FROM_FIELD, Map.of(field.getName(), pollen));
            complete(user, COLLECT_GOO, Map.of("", pollen));
        }

        double instantHoney = pollen * stats.get(Stats.INSTANT_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(instantColorPollen);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(Stats.GOO_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        honey *= stats.get(Stats.HONEY_PER_POLLEN);

        user.changeHoneyAmount(honey);
        user.changePollenAmount(pollen);
    }

    @EventHandler
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        event.setFoodLevel(20);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        val player = event.getWhoClicked();
        event.setCancelled(player.getGameMode() != GameMode.CREATIVE);
    }

    @EventHandler
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        val player = event.getPlayer();
        event.setCancelled(player.getGameMode() != GameMode.CREATIVE);
    }

    @RepeatingTask(period = 20)
    public class OverlayUpdater extends BukkitRunnable {

        @Override
        public void run() {
            for (val player : Bukkit.getOnlinePlayers()) {
                User user = player.getBungeePlayer();

                new AdvancedModTransfer()
                        .writeString(Utils.formatNumber(user.getHoney()))
                        .send("bss:update_honey", player);

                val pollen = user.getPollen();
                val capacity = user.getCapacity();

                new AdvancedModTransfer()
                        .writeDouble(pollen / capacity)
                        .writeString(Utils.formatNumber(pollen))
                        .writeString(Utils.formatNumber(capacity))
                        .send("bss:update_pollen", player);
            }
        }

    }

}
