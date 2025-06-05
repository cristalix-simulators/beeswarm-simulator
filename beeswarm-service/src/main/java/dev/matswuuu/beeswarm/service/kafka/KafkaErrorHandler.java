package dev.matswuuu.beeswarm.service.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.errors.RecordDeserializationException;
import org.jetbrains.annotations.NotNull;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.support.KafkaUtils;

import java.util.List;

@Slf4j
public class KafkaErrorHandler implements CommonErrorHandler {

    private void handle(Exception exception, Consumer<?, ?> consumer) {
        if (exception instanceof RecordDeserializationException deserializationException) {
            if (deserializationException.getCause() instanceof ClassCastException) {
                consumer.seek(deserializationException.topicPartition(), deserializationException.offset() + 1L);
                consumer.commitSync();
                return;
            }
        }

        log.error("Error during deserialization", exception);
    }

    @Override
    public boolean handleOne(Exception thrownException,
                             ConsumerRecord<?, ?> record,
                             Consumer<?, ?> consumer,
                             MessageListenerContainer container) {
        handle(thrownException, consumer);
        return true;
    }

    @Override
    public void handleOtherException(Exception thrownException,
                                     Consumer<?, ?> consumer,
                                     MessageListenerContainer container,
                                     boolean batchListener) {
        handle(thrownException, consumer);
    }

    @Override
    public void handleRemaining(Exception thrownException,
                                List<ConsumerRecord<?, ?>> records,
                                Consumer<?, ?> consumer,
                                MessageListenerContainer container) {
        handle(thrownException, consumer);
    }

    @Override
    public void handleBatch(Exception thrownException,
                            ConsumerRecords<?, ?> data,
                            Consumer<?, ?> consumer,
                            MessageListenerContainer container,
                            Runnable invokeListener) {
        handle(thrownException, consumer);
    }

}