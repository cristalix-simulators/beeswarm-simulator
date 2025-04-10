package dev.matswuuu.beeswarm.service.kafka;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.matswuuu.beeswarm.util.BoosterConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;

@EnableKafka
@Configuration
public class KafkaConfiguration {

    @Bean
    public KafkaAdmin.NewTopics boosterTopics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder.name(BoosterConstants.BOOSTER)
                        .partitions(1)
                        .build()
        );
    }

}
