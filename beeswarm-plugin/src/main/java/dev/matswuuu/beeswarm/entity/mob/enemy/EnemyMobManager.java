package dev.matswuuu.beeswarm.entity.mob.enemy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.reward.ItemReward;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityDestroy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EnemyMobManager {

    GamePlayerService gamePlayerService;
    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs;

    public void removeEntity(Player player, AbstractMob<?> mob) {
        var entityId = mob.getEntity().id;
        for (var p : Bukkit.getOnlinePlayers()) {
            if (!p.equals(player))
                PlayerUtil.sendPacket(p, new PacketPlayOutEntityDestroy(entityId));
        }
    }

    @SneakyThrows
    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var userMobs = event.getGamePlayer().getMobs();
        for (var v : jsonEnemyMobs.values())
            userMobs.add((EnemyMob) objectMapper.readValue(v.getValue().toString(), v.getKey()));
    }

    // todo: try fix
    @GenericEventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class, player.getWorld())) {
            for (var mob : user.getTargetMobs())
                PlayerUtil.sendPacket(player, new PacketPlayOutEntityDestroy(mob.getEntity().id));
        }
    }

    @GenericEventHandler
    public void onGamePlayerQuit(GamePlayerQuitEvent<User> event) {
        var user = event.getGamePlayer();
        for (var mob : new ArrayList<>(user.getTargetMobs()))
            new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<?> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        user.getTargetMobs().remove(mob);
        mob.getEntity().die();
        ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, user, mob.getUuid());
    }

    @GenericEventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent<?> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        var rewards = new HashSet<ItemReward>();
        var itemReward = mob.getItemReward();
        var size = itemReward.size();
        for (int i = 0; i < size / 3; i++)
            rewards.add(itemReward.get());

        var items = new HashMap<String, Long>();
        var random = new Random();
        for (var i : rewards) {
            var min = i.getMin();
            var max = i.getMax();
            var amount = min >= max ? max : random.nextLong(min, max);
            items.put(i.getItemName(), amount);
        }

        new RewardUserEvent(user, I18N.BEESWARM_MOB_GOT_REWARD)
                .setHoney(mob.getHoneyReward())
                .setItems(items)
                .setBattlePoints(mob.getBattlePoints())
                .callEvent();

        var mobName = mob.getName();
        new UserCompleteTaskEvent(user, QuestRequirement.KILL_MOB, mobName, 1L).callEvent();
        log.debug("{} killed {}", user.getId(), mobName);

        mob.getEntity().die();
        ModTransferManager.get()
                .send(ModTransferChannel.REMOVE_ENTITY, user, mob.getUuid())
                .send(ModTransferChannel.MOB_RESPAWN_TEXT_UPDATE, user,
                        mob.getOriginalName(),
                        mob.getTimeCreated(),
                        (int) (mob.getRespawnCooldown() * user.getStats().get(Stats.MOB_RESPAWN_TIME)));
    }

}
