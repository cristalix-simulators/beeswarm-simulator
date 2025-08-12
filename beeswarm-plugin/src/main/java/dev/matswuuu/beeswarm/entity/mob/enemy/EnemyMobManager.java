package dev.matswuuu.beeswarm.entity.mob.enemy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.event.user.mob.enemy.EnemyMobDieEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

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
        var targets = new ArrayList<>(user.getTargetMobs());
        for (var mob : targets)
            new EnemyMobDieEvent<>(user, mob).callEvent();
    }

    @GenericEventHandler
    public void onEnemyMobDie(EnemyMobDieEvent<?> event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();

        user.getTargetMobs().remove(mob);
        mob.getEntity().die();
    }

}
