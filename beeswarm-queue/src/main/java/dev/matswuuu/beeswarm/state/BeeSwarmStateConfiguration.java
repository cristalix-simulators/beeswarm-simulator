package dev.matswuuu.beeswarm.state;

import dev.matswuuu.sprukkit.queue.LoadingProgressProvider;
import dev.matswuuu.sprukkit.queue.ProgressData;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeeSwarmStateConfiguration {

    @Bean
    public LoadingProgressProvider loadingProgressProvider(StateService stateService) {
        return _ -> new ProgressData(stateService.getTitle(), 0.5);
    }

}
