package dev.matswuuu.beeswarm.guide.configuration;

import dev.matswuuu.beeswarm.guide.GuideStage;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties("guide")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideConfiguration {

    List<GuideStage> stages;

}
