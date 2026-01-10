package dev.matswuuu.beeswarm.service.discord;

import dev.matswuuu.beeswarm.service.BeeSwarmApplication;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.hooks.AnnotatedEventManager;
import net.dv8tion.jda.api.requests.GatewayIntent;

import java.util.EnumSet;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NotificationService {

    private static final long CHANNEL_ID = 1422596566564470875L;

    JDA jda;

    @SneakyThrows
    public NotificationService() {
        this.jda =  JDABuilder.createDefault(BeeSwarmApplication.DISCORD_TOKEN, EnumSet.allOf(GatewayIntent.class))
                .setEventManager(new AnnotatedEventManager())
                .build();
        jda.awaitReady();
    }

    private boolean isEnabled() {
        return BeeSwarmApplication.PROFILE.equals("prod");
    }

    public void sendNotification(String text) {
        if (!isEnabled()) return;

        var channel = jda.getTextChannelById(CHANNEL_ID);
        channel.sendMessage(text).queue();
    }

}
