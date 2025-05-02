package dev.matswuuu.beeswarm.service.kafka;

import dev.matswuuu.beeswarm.util.Topics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;

import java.time.Duration;

@EnableKafka
@Configuration
public class KafkaConfiguration {

    @Bean
    public KafkaMessageListenerContainer<String, Object> kafkaMessageListenerContainer(
            ConsumerFactory<String, Object> consumerFactory) {
        var containerProperties = new ContainerProperties(Topics.REPLIES);
        return new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
    }

    @Bean
    public ReplyingKafkaTemplate<String, Object, Object> replyingKafkaTemplate(
            ProducerFactory<String, Object> producerFactory,
            KafkaMessageListenerContainer<String, Object> kafkaMessageListenerContainer) {
        var kafkaTemplate = new ReplyingKafkaTemplate<>(producerFactory, kafkaMessageListenerContainer);
        kafkaTemplate.setDefaultReplyTimeout(Duration.ofSeconds(10));
        kafkaTemplate.setSharedReplyTopic(true);
        return kafkaTemplate;
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, Object>> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            ReplyingKafkaTemplate<String, Object, Object> replyingKafkaTemplate
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();
        factory.setConsumerFactory(consumerFactory);
        factory.setReplyTemplate(replyingKafkaTemplate);
        return factory;
    }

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
