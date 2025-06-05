package dev.matswuuu.beeswarm.structure.antaccessor;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import dev.matswuuu.sprukkit.commons.PropertiesReader;
import dev.matswuuu.sprukkit.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

@ConfigurationProperties("challenge.ant")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AntChallengeConfiguration {

    Map<String, Map.Entry<Class<?>, JsonObject>> antsJson = new HashMap<>();
    Duration duration;
    int lawnmowerRound;
    CylinderBB lawnmowerArea;
    int requirementPerRound;
    Map<Integer, Map<String, Integer>> waves;
    TreeMap<Integer, Collection<Reward>> rewards;
    Field antField;

    @Autowired
    @SneakyThrows
    public void setAntsJson(PropertiesReader propertiesReader) {
        var array = propertiesReader.getJsonElement("mob", "ant").getAsJsonArray();

        for (var j : array) {
            var obj = j.getAsJsonObject();
            var name = obj.get("name").getAsString();
            var mobClass = Class.forName(obj.get("class").getAsString());
            antsJson.put(name, Map.entry(mobClass, obj));
        }
    }

    @Autowired
    public void setAntField(FieldService fieldService) {
        this.antField = fieldService.getField("ant");
        var fieldBoundingBox = antField.getBoundingBox();
        this.lawnmowerArea = new CylinderBB(
                fieldBoundingBox.getMid(), fieldBoundingBox.getRadius() - 2, 0);
    }

}
