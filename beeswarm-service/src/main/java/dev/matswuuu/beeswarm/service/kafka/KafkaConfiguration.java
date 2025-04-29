package dev.matswuuu.beeswarm.service.kafka;

import dev.matswuuu.beeswarm.util.Topics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.CommonErrorHandler;

@EnableKafka
@Configuration
public class KafkaConfiguration {

    @Bean
    public CommonErrorHandler errorHandler() {
        return new KafkaErrorHandler();
    }

    @Bean
    public KafkaAdmin.NewTopics boosterTopics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder.name(Topics.BOOSTER)
                        .partitions(1)
                        .build()
        );
    }

}
