package dev.matswuuu.beeswarm.service.configuration.donate.booster;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.data.donate.booster.BoosterData;
import dev.matswuuu.beeswarm.service.util.properties.ClassProperties;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.*;

@Configuration
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BoosterConfiguration {

    Map<String, ClassProperties> boosters = new HashMap<>() ;

    @Autowired
    public void load(PropertiesReader propertiesReader) {
        var array = propertiesReader.getJsonArray("beeswarm.donate.boosters");
        for (var json : array) {
            var obj = json.getAsJsonObject();
            var boosterName = obj.get("boosterName").getAsString();
            boosters.put(boosterName, new ClassProperties(obj));
        }
    }

    public ClassProperties getBooster(String boosterName) {
        return boosters.get(boosterName);
    }

}
