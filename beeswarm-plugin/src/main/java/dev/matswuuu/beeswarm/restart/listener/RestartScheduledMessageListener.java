package dev.matswuuu.beeswarm.restart.listener;

import dev.matswuuu.beeswarm.restart.RestartService;
import dev.matswuuu.beeswarm.restart.message.RestartMessage;
import dev.matswuuu.beeswarm.util.Topics;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RestartScheduledMessageListener {

    RestartService restartService;

    @KafkaListener(topics = Topics.RESTART, groupId = "${REALM_TYPE}-${REALM_ID}-group")
    public void onMessage(RestartMessage restartMessage) {
        restartService.setScheduledRestart(restartMessage);
    }

}
