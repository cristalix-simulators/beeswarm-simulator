package dev.matswuuu.beeswarm.service.chat.listener;

import dev.matswuuu.beeswarm.util.Topics;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ChatMessageListener {

    @KafkaListener(
            topics = Topics.CHAT,
            groupId = "${REALM_TYPE}-${REALM_ID}-group"
    )
    public void onMessageReceived() {

    }

}
