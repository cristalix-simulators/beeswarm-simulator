package dev.matswuuu.beeswarm.service.discord;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.dv8tion.jda.api.JDA;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NotificationService {

    private static final long CHANNEL_ID = 1422596566564470875L;

    JDA jda;
    Environment environment;

    private boolean isEnabled() {
        return ArrayUtils.contains(environment.getActiveProfiles(), "prod");
    }

    public void sendNotification(String text) {
        if (!isEnabled()) return;

        var channel = jda.getTextChannelById(CHANNEL_ID);
        channel.sendMessage(text).queue();
    }

}
