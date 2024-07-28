package dev.matswuuu.beeswarm.mob.enemymob.areamob;

import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobKillUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMobManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;

import java.awt.geom.Area;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class AreaMobManager implements Listener {

    UserRepository userRepository;
    ItemService itemService;
    EnemyMobManager enemyMobManager;

//    @EventHandler
//    public void onUserEnemyMobSpawn(UserEnemyMobSpawnEvent event) {
//        if (!(event.getMob() instanceof AreaMob mob)) return;
//
//        var user = event.getGamePlayer();
//        var x = event.getX();
//        var y = event.getY();
//        var z = event.getZ();
//
//        enemyMobManager.addTargetMob(user, mob);
//
//        var name = mob.getName();
//        if (name.contains("%"))
//            name = name.substring(0, name.length() - 2);

//        new AdvancedModTransfer()
//                .writeUUID(mob.getUuid())
//                .writeItem(Utils.getProfileSkull("enemy/" + name))
//                .writeInt(x)
//                .writeInt(y)
//                .writeInt(z)
//                .writeInt(mob.getHealth())
//                .writeDouble(mob.getSpeed())
//                .writeFloat(mob.getWidth())
//                .writeFloat(mob.getHeight())
//                .writeDouble(mob.getScale())
//                .send("bss:create_field_mob", user);
//    }
//
    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        User user = UserUtil.getUser(player);

        for (var mob : user.getMobs().values())
            if (mob.isAlive() && mob instanceof AreaMob)
                new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    private void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        for (var mob : event.getGamePlayer().getTargetMobs())
            if (mob instanceof AreaMob areaMob) areaMob.restore();
    }

    @GenericEventHandler
    private void onEnemyMobDie(EnemyMobDieEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    private void onEnemyMobKillUserEvent(EnemyMobKillUserEvent<AreaMob> event) {
        event.getMob().restore();
    }

    @GenericEventHandler
    private void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        if (!(event.getMob() instanceof AreaMob areaMob)) return;

        areaMob.setAlive(false);
        var user = event.getGamePlayer();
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
