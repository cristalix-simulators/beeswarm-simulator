package dev.matswuuu.beeswarm.entity.mob.enemy;

import com.google.gson.JsonObject;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import lombok.SneakyThrows;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockPistonEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class EnemyMobConfiguration {

    @Bean
    @SneakyThrows
    public Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs(PropertiesReader propertiesReader) {
        var array = propertiesReader.getJsonElement("mob", "enemy")
                .getAsJsonArray();

        var map = new HashMap<String, Map.Entry<Class<?>, JsonObject>>();
        for (var j : array) {
            var obj = j.getAsJsonObject();
            var name = obj.get("name").getAsString();
            var mobClass = Class.forName(obj.get("class").getAsString());
            map.put(name, Map.entry(mobClass, obj));
        }

        return map;
    }

    @Bean
    public Map<String, Location> enemyMobsSpawnPoints(GameWorldService gameWorldService,
                                                      Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs) {
        return jsonEnemyMobs.keySet().stream()
                .collect(Collectors.toMap(
                        mobId -> mobId,
                        mobId -> gameWorldService.getUniquePointLocation(new String[]{"enemy-mob", mobId})
                ));
    }

}
