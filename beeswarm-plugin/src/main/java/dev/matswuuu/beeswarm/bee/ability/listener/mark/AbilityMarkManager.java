package dev.matswuuu.beeswarm.bee.ability.listener.mark;

import com.google.common.collect.*;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.effect.EffectService;
import dev.matswuuu.beeswarm.hive.bee.ability.mark.Mark;
import dev.matswuuu.beeswarm.payload.bee.ability.mark.MarkAddPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.annotation.scheduling.BukkitSync;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.message.serializer.json.JsonMessageSerializer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityMarkManager {

    Multimap<UUID, MarkData> markMap = HashMultimap.create();
    Map<UUID, Boolean> intersectedMarksMap = new HashMap<>();
    EffectService effectService;
    MessageService messageService;

    @BukkitSync
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.SECONDS)
    public void run() {
        var current = System.currentTimeMillis();
        markMap.entries().removeIf(e -> {
            var gamePlayer = GamePlayerUtil.getGamePlayer(e.getKey());
            if (gamePlayer == null) return true;

            var data = e.getValue();
            if (current >= data.getRemoveTime()) {
                removeMark(gamePlayer, data);
                return true;
            } else {
                return false;
            }
        });

        for (var e : markMap.asMap().entrySet()) {
            var gamePlayer = GamePlayerUtil.getGamePlayer(e.getKey());
            var marks = e.getValue();
            updateIntersection(gamePlayer, marks);
        }
    }

    private void updateIntersection(User gamePlayer, Collection<MarkData> marks) {
        var playerPos = gamePlayer.getPlayer().getLocation().toVector();
        var wasIntersected = intersectedMarksMap.getOrDefault(gamePlayer.getId(), false);
        var intersected = marks.stream()
                .anyMatch(mark -> playerPos.isInAABB(mark.getPosMin(), mark.getPosMax()));

        if (!wasIntersected && intersected) {
            intersectedMarksMap.put(gamePlayer.getId(), true);

            var activeEffects = Set.copyOf(gamePlayer.getEffects().get("pollen-mark"));
            for (var effect : activeEffects) {
                effectService.stopEffect(gamePlayer, effect);
            }

            var effects = marks.stream()
                    .map(data -> data.getMark().getContainer())
                    .collect(Collectors.toSet());
            for (var effect : effects) {
                effectService.startEffect(gamePlayer, effect);
            }
        } else if (wasIntersected && !intersected) {
            intersectedMarksMap.put(gamePlayer.getId(), false);

            var activeEffects = Set.copyOf(gamePlayer.getEffects().get("pollen-mark"));
            for (var effect : activeEffects) {
                effectService.stopEffect(gamePlayer, effect);
            }
        }
    }

    public void addMark(User gamePlayer, Bee bee, Mark mark, Location location) {
        var size = mark.getSize();
        var halfSize = size / 2;
        var lifetime = mark.getDuration0().toMillis() +
                mark.getPerLevelDuration() * bee.getLevel();
        var posMin = location.clone().toVector().add(new Vector(-halfSize, -halfSize, -halfSize));
        var posMax = location.clone().toVector().add(new Vector(halfSize, halfSize, halfSize));
        var data = new MarkData(mark, System.currentTimeMillis() + lifetime, posMin, posMax);
        markMap.put(gamePlayer.getId(), data);

        var locationV3 = new V3(location.getX(), location.getY(), location.getZ());
        var payload = new MarkAddPayload(
                locationV3, size, mark.getModelPath(), lifetime);
        messageService.send(gamePlayer.getPlayer(), MessageChannel.MARK_ADD,
                payload, JsonMessageSerializer.class);
    }

    private void removeMark(User gamePlayer, MarkData data) {
        var effect = data.getMark().getContainer();
        effectService.stopEffect(gamePlayer, effect);
    }

    public void removeMarks(User gamePlayer) {
        var playerId = gamePlayer.getId();
        for (var data : markMap.get(playerId)) {
            removeMark(gamePlayer, data);
        }
        markMap.removeAll(playerId);
        intersectedMarksMap.remove(playerId);
    }

}
