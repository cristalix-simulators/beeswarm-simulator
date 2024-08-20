package dev.matswuuu.beeswarm.mob.enemymob.area;

import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobKillUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMobManager;
import dev.matswuuu.beeswarm.mob.enemymob.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemymob.reward.ItemReward;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.packet.PacketHandler;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobManager implements Listener {

    UserRepository userRepository;

    @GenericEventHandler
    public void onEnemyMobSpawn(EnemyMobSpawnEvent<AreaMob> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        var player = user.getPlayer();
        var entity = mob.createEntity(event.getLocation());

        for (var p : Bukkit.getOnlinePlayers()) {
            if (!p.equals(player))
                PlayerUtil.sendPacket(p, new PacketPlayOutEntityDestroy(entity.id));
        }

        entity.setTarget(player);
        user.getTargetMobs().add(mob);
        ModTransferManager.get().send("bss:create-area-mob", user, mob);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        User user = UserUtil.getUser(event.getPlayer());
        for (var mob : user.getTargetMobs())
            if (mob instanceof AreaMob) new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        for (var mob : event.getGamePlayer().getTargetMobs())
            if (mob instanceof AreaMob areaMob) areaMob.restore();
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    public void onEnemyMobKillUserEvent(EnemyMobKillUserEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<AreaMob> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        mob.setAlive(false);

        var honey = mob.getHoneyReward();
        user.setHoney(user.getHoney() + honey);
        user.setTotalHoney(user.getTotalHoney() + honey);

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
