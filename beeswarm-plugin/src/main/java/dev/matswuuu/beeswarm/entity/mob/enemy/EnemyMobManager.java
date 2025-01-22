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
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.util.V3;

import java.util.*;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager {

    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs;

    @SneakyThrows
    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var userMobs = event.getGamePlayer().getMobs();
        for (var e : jsonEnemyMobs.values())
            userMobs.add((EnemyMob) objectMapper.readValue(e.getValue().toString(), e.getKey()));
    }

    @SneakyThrows
    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var userMobs = event.getGamePlayer().getMobs();
        var userMobsNames = userMobs.stream()
                .map(AbstractMob::getOriginalName)
                .toList();
        var entries = jsonEnemyMobs.values().stream()
                .filter(e -> !userMobsNames.contains(
                        e.getValue().get("name").getAsString()))
                .toList();

        for (var e : entries)
            userMobs.add((EnemyMob) objectMapper.readValue(e.getValue().toString(), e.getKey()));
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
        if (itemReward != null) {
            var size = itemReward.size();
            for (int i = 0; i < size / 3; i++)
                rewards.add(itemReward.get());
        }

        var items = new HashMap<String, Long>();
        for (var i : rewards) {
            var min = i.getMin();
            var max = i.getMax();
            var amount = min >= max ? max : RandomUtils.nextLong(min, max);
            items.put(i.getItemName(), amount);
        }

        var honeyReward = mob.getHoneyReward();
        var battlePoints = mob.getBattlePoints();
        if (honeyReward > 0 || !items.isEmpty() || battlePoints > 0) {
            new RewardUserEvent(user, I18N.BEESWARM_MOB_GOT_REWARD)
                    .setHoney(honeyReward)
                    .setItems(items)
                    .setBattlePoints(battlePoints)
                    .callEvent();
        }

        var mobName = mob.getName();
        new UserCompleteTaskEvent(user, QuestRequirement.KILL_MOB, mobName, 1).callEvent();
        log.info("{} killed {}", user.getId(), mobName);

        mob.getEntity().die();
        ModTransferManager.get().send(ModTransferChannel.REMOVE_ENTITY, user, mob.getUuid());
        if (user.getMobs().contains(mob)) {
            var respawnCooldown = mob.getRespawnCooldown();
            ModTransferManager.get().send(ModTransferChannel.MOB_RESPAWN_TEXT_UPDATE, user,
                    mob.getOriginalName(),
                    mob.getTimeCreated(),
                    (int) (respawnCooldown - respawnCooldown * user.getStatMap().getValue(StatName.MOB_RESPAWN_TIME)));
        }
    }

}
