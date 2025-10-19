package dev.matswuuu.beeswarm.discord.configuration;

import dev.matswuuu.beeswarm.discord.CostylListenerDiscord;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.hooks.AnnotatedEventManager;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumSet;

@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class JDAConfiguration {

    @Value("${beeswarm.discord.token}")
    String token;

    @SneakyThrows
    @Bean
    public JDA jda(CostylListenerDiscord listenerDiscord) {
        var jda = JDABuilder.createDefault(token, EnumSet.allOf(GatewayIntent.class))
                .setEventManager(new AnnotatedEventManager())
                .addEventListeners(listenerDiscord)
                .build();
        jda.awaitReady();

        jda.getGuildById("1200011335522603100").updateCommands().addCommands(
                Commands.slash("top", "top")
                        .addOption(OptionType.STRING, "key", "lb key", true)
                        .addOption(OptionType.STRING, "col", "collection",      true)
                        .addOption(OptionType.INTEGER, "limit", "limit", true)
                        .addOption(OptionType.INTEGER, "mode", "mode", true),
                Commands.slash("rp", "Получить ссылку на актуальный ресурспак")
        ).queue();

        return jda;
    }

}
