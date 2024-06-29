package org.matswuuu.command.screen;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.quest.BearQuestMenuManager;
import org.matswuuu.quest.BearQuestService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.quests")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenQuestScreenCommand implements CommandListener {

    BearQuestMenuManager bearQuestMenuManager;

    @Setter
    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User sender) {
        bearQuestMenuManager.sendQuests(sender);
        return true;
    }

}
