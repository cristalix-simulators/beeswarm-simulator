package dev.matswuuu.beeswarm.entity.mob.enemy.area;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMobManager;
import dev.matswuuu.beeswarm.entity.mob.enemy.reward.ItemReward;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobManager {

    UserRepository userRepository;
    EnemyMobManager enemyMobManager;

    @GenericEventHandler
    public void onEnemyMobSpawn(EnemyMobSpawnEvent<AreaMob> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        var player = user.getPlayer();
        var entity = mob.createEntity(event.getLocation());

        entity.setTarget(player);
        enemyMobManager.removeEntity(player, mob);
        user.getTargetMobs().add(mob);
        ModTransferManager.get().send(ModTransferChannel.MOB_AREA_CREATE, user, mob);
    }

    @GenericEventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var user = UserUtil.getUser(event.getPlayer());
        for (var mob : new ArrayList<>(user.getTargetMobs()))
            if (mob instanceof AreaMob) new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<AreaMob> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        mob.setAlive(false);

        var honey = mob.getHoneyReward();
        user.setHoney(user.getHoney() + honey);
        user.getLeaderboardData().merge(LeaderboardKey.TOTAL_HONEY, (long) honey, Long::sum);

        var rewards = new HashSet<ItemReward>();
        var itemReward = mob.getItemReward();
        var size = itemReward.size();
        for (int i = 0; i < size / 3; i++)
            rewards.add(itemReward.get());

        var random = new Random();
        var components = new ArrayList<BaseComponent>();
        for (var i : rewards) {
            var min = i.getMin();
            var max = i.getMax();
            var amount = min >= max ? max : random.nextInt(min, max);
            var item = userRepository.changeItemAmount(user, i.getItemName(), amount);
            components.add(new TranslatableComponent(
                    I18n.of("beeswarm.util.amount2", item.getLocalizedName(), amount)));
        }

        var component = new TranslatableComponent("beeswarm.mob.enemy.defeated");
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                components.toArray(BaseComponent[]::new)));

        user.getPlayer().sendMessage(component);
    }

}
