package dev.matswuuu.beeswarm.guide;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.List;

@DependsOn("stringToLocationConverter")
@ConfigurationProperties("guide")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GuideNPCConfiguration {

    List<GuideNPC> npcs;

    @Bean
    public List<GuideNPC> guideNPCS() {
        return npcs;
    }

}
