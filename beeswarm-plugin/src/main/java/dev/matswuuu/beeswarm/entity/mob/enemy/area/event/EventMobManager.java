package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.mob.EventMobDieEvent;
import dev.matswuuu.beeswarm.event.mob.EventMobSpawnEvent;
import dev.matswuuu.beeswarm.event.user.field.UserIntersectFieldEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserAttackEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.mob.enemy.event.EventMobDefeatedEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import dev.matswuuu.sprukkit.library.util.I18n;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityMetadata;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntity;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class EventMobManager {

    Map<UUID, EventMob> mobs = new HashMap<>();
    GamePlayerService gamePlayerService;

    @GenericEventHandler
    public void onEventMobSpawn(EventMobSpawnEvent<?> event) {
        var mob = event.getMob();
        mobs.put(mob.getUuid(), mob);

        var spawnLocation = event.getSpawnLocation();
        mob.createEntity(spawnLocation);

        I18n.broadcastI18NMessage(event.getSpawnMessage());
        ModTransferManager.get().sendAll(
                ModTransferChannel.MOB_EVENT_CREATE, spawnLocation.getWorld(), mob);
    }

    public EventMob getMob(UUID uuid) {
        return mobs.get(uuid);
    }

    @GenericEventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        mobs.values().stream()
                .filter(mob -> mob.getLocation().getWorld().equals(player.getWorld()))
                .forEach(mob -> ModTransferManager.get().send(ModTransferChannel.MOB_EVENT_CREATE, player, mob));
    }

    @GenericEventHandler
    public void onUserIntersectField(UserIntersectFieldEvent event) {
        var user = event.getGamePlayer();
        var currentMobs = mobs.values().stream()
                .filter(m -> m.getField().equals(event.getField()))
                .toList();

        for (var mob : currentMobs) {
            if (event.isIntersect()) {
                user.getTargetMobs().add(mob);
                ModTransferManager.get().send(ModTransferChannel.TARGET_MOB_ADD, user, mob.getUuid());
            } else {
                user.getTargetMobs().remove(mob);
                ModTransferManager.get().send(ModTransferChannel.TARGET_MOB_REMOVE, user, mob.getUuid());
            }
        }
    }

    private void removeMob(EventMob mob) {
        mob.getEntity().die();

        var uuid = mob.getUuid();
        mobs.remove(uuid);
        ModTransferManager.get().sendAll(ModTransferChannel.REMOVE_ENTITY, uuid);
    }

    @GenericEventHandler
    public void onEventMobDie(EventMobDieEvent<?> event) {
        I18n.broadcastI18NMessage(event.getDieMessage());
        removeMob(event.getMob());
    }

    @GenericEventHandler
    public void onEventModDefeated(EventMobDefeatedEvent<?> event) {
        removeMob(event.getMob());
    }

    @GenericEventHandler
    public void onUserAttackEnemyMobEvent(UserAttackEnemyMobEvent<EventMob> event) {
        var uuid = event.getGamePlayer().getId();
        event.getMob().addAttackerDamage(uuid, event.getDamage());
    }

    public int countMobHealth(Field field, int health) {
        for (var user : gamePlayerService.getOnlineGamePlayers(User.class)) {
            var bees = user.getBees();
            var total = bees.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Bee::getLevel)
                    .sum();
            health += total * bees.size();
        }

        var beesRequired = field.getBeesRequired();
        return beesRequired == 0 ? health : health * beesRequired / 10;
    }

}
