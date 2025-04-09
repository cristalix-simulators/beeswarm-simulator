package dev.matswuuu.beeswarm.service.kafka;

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
                TopicBuilder.name(BoosterConstants.BOOSTER_BUY)
                        .partitions(1)
                        .build(),
                TopicBuilder.name(BoosterConstants.BOOSTER_START)
                        .partitions(1)
                        .build(),
                TopicBuilder.name(BoosterConstants.BOOSTER_END)
                        .partitions(1)
                        .build(),
                TopicBuilder.name(BoosterConstants.BOOSTER_EXTEND)
                        .partitions(1)
                        .build(),
                TopicBuilder.name(BoosterConstants.BOOSTER_STOP)
                        .partitions(1)
                        .build(),
                TopicBuilder.name(BoosterConstants.BOOSTER_THX)
                        .partitions(1)
                        .build()
        );
    }

}
