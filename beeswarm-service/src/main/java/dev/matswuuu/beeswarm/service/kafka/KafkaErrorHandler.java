package dev.matswuuu.beeswarm.service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jetbrains.annotations.NotNull;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.KafkaUtils;

@Slf4j
public class KafkaErrorHandler implements CommonErrorHandler {

    @Override
    public boolean handleOne(@NotNull Exception exception,
                             @NotNull ConsumerRecord<?, ?> record,
                             @NotNull Consumer<?, ?> consumer,
                             @NotNull MessageListenerContainer container) {
        log.error("Error handling record {}", KafkaUtils.format(record), exception);
        return false;
    }

    @Override
    public void handleOtherException(@NotNull Exception exception,
                                     @NotNull Consumer<?, ?> consumer,
                                     @NotNull MessageListenerContainer container,
                                     boolean batchListener) {
        log.error("Error handling record", exception);
    }

}
