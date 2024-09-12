package dev.matswuuu.beeswarm.entity.mob.enemy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMobManager;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.packet.PacketHandler;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EnemyMobManager {

    PacketHandler packetHandler;
    GamePlayerService gamePlayerService;
    EventMobManager eventMobManager;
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

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var player = event.getPlayer();
        packetHandler.onPacketOut(PacketPlayOutSpawnEntityLiving.class, player, (_, packet) -> {
            if (packet.c != -1) return;

            // set entity type id so the client could recognize it
            packet.c = user.getMobs().stream()
                    .filter(mob -> mob.getUuid().equals(packet.b))
                    .map(EnemyMob::getEntityTypeId)
                    .findFirst()
                    .orElseGet(() -> {
                        var mob = eventMobManager.getMob(packet.b);
                        return mob == null ? EntityType.ARMOR_STAND.typeId : mob.getEntityTypeId();
                    });
        });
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

        var battlePoints = mob.getBattlePoints();
        if (battlePoints > 0) {
            user.setBattlePoints(user.getBattlePoints() + battlePoints);
            new UserCompleteTaskEvent(user, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
            user.getLeaderboardData().merge(LeaderboardKey.BATTLE_POINT, (long) battlePoints, Long::sum);
        }

        var mobName = mob.getName();
        new UserCompleteTaskEvent(user, QuestRequirement.KILL_MOB, mobName, 1L).callEvent();
        log.debug("{} killed {}", user.getId(), mobName);

        mob.getEntity().die();
        ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, user, mob.getUuid());
    }

}
