package org.matswuuu.mob.enemymob.areamob;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.event.mob.EnemyMobKillUserEvent;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.mob.UserEnemyMobDespawnEvent;
import org.matswuuu.event.mob.UserEnemyMobSpawnEvent;
import org.matswuuu.event.user.UserQuitEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.ItemService;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.mob.enemymob.EnemyMobManager;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class AreaMobManager implements Manager {

    UserRepository userRepository;
    ItemService itemService;
    EnemyMobManager enemyMobManager;

    @EventHandler
    public void onUserEnemyMobSpawn(UserEnemyMobSpawnEvent event) {
        if (!(event.getMob() instanceof AreaMob mob)) return;

        var user = event.getUser();
        var x = event.getX();
        var y = event.getY();
        var z = event.getZ();

        enemyMobManager.addTargetMob(user, mob);

        var name = mob.getName();
        if (name.contains("%"))
            name = name.substring(0, name.length() - 2);

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .writeItem(Utils.getProfileSkull("enemy/" + name))
                .writeInt(x)
                .writeInt(y)
                .writeInt(z)
                .writeInt(mob.getHealth())
                .writeDouble(mob.getSpeed())
                .writeFloat(mob.getWidth())
                .writeFloat(mob.getHeight())
                .writeDouble(mob.getScale())
                .send("bss:create_field_mob", user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        User user = player.getBungeePlayer();

        for (var mob : user.getMobs().values())
            if (mob.isAlive() && mob instanceof AreaMob)
                new UserEnemyMobDespawnEvent(user, mob).callEvent();
    }

    @EventHandler
    private void onUserQuit(UserQuitEvent event) {
        var user = event.getUser();
        for (var mob : user.getTargetMobs())
            if (mob instanceof AreaMob areaMob) areaMob.restore();
    }

    @EventHandler
    private void onUserEnemyMobDespawn(UserEnemyMobDespawnEvent event) {
        if (!(event.getMob() instanceof AreaMob areaMob)) return;
        areaMob.restore();
    }

    @EventHandler
    private void onEnemyMobKillUserEvent(EnemyMobKillUserEvent event) {
        if (!(event.getMob() instanceof AreaMob areaMob)) return;
        areaMob.restore();
    }

    @EventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof AreaMob areaMob)) return;

        areaMob.setAlive(false);
        var user = event.getUser();
        userRepository.changeHoneyAmount(user, areaMob.getHoneyReward());

        var rewards = new HashSet<EnemyMob.ItemReward>();
        var itemReward = areaMob.getItemReward();
        var size = itemReward.size();
        for (int i = 0; i < size / 3; i++)
            rewards.add(itemReward.get());

        var random = new Random();
        var components = new ArrayList<BaseComponent>();
        for (var i : rewards) {
            var min = i.min();
            var max = i.max();
            var amount = min >= max ? max : random.nextInt(min, max);
            var item = itemService.getItem(i.itemName());

            userRepository.changeItemAmount(user, item, amount);
            components.add(new TranslatableComponent(
                    I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));
        }

        var component = new TranslatableComponent("beeswarm.mob.enemy.defeated");
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                components.toArray(BaseComponent[]::new)));

        user.getPlayer().sendMessage(component);
    }

}
