package dev.matswuuu.beeswarm.user.mongo.converter.enemymob;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.hive.bee.BeeService;
import dev.matswuuu.beeswarm.item.base.egg.EggService;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

import java.util.Map;

@ReadingConverter
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DocumentToEnemyMobConverter implements Converter<Document, EnemyMob> {

    ObjectMapper objectMapper;
    Map<String, Map.Entry<Class<?>, JsonObject>> jsonEnemyMobs;

    @SneakyThrows
    @Override
    public EnemyMob convert(@NotNull Document source) {
        var name = source.getString("name");
        var entry = jsonEnemyMobs.get(name);
        var mob = (EnemyMob) objectMapper.readValue(entry.getValue().toString(), entry.getKey());
        mob.setTimeCreated(source.getLong("timeCreated"));
        if (mob.isSaveHealth()) mob.setHealth(source.getInteger("health"));
        return mob;
    }

}
