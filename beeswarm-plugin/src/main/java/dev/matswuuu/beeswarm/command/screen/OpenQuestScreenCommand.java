package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.quest.BearQuestMenuManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenQuestScreenCommand {

    BearQuestMenuManager bearQuestMenuManager;

    @CommandHandler
    public void execute(User sender) {
        bearQuestMenuManager.sendQuests(sender);
    }

}
