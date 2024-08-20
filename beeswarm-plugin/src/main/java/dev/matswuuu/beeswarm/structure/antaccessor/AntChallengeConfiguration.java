package dev.matswuuu.beeswarm.structure.antaccessor;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@DependsOn("fieldService")
@ConfigurationProperties("challenge.ant")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AntChallengeConfiguration {

    Map<Integer, Map<String, Integer>> waves;
    TreeMap<Integer, String> rewards;
    Field antField;

    @Autowired
    public void setAntField(FieldService fieldService) {
        this.antField = fieldService.getField("ant");
    }

}
