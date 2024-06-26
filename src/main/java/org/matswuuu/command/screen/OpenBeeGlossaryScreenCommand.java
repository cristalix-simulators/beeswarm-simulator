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
import org.bukkit.entity.Player;
import org.matswuuu.guide.glossary.bee.BeeGlossaryManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.beeglossary")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class OpenBeeGlossaryScreenCommand implements CommandListener {

//    BeeGlossaryManager beeGlossaryManager;

    @Setter
    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(Player sender) {
//        beeGlossaryManager.loadGlossary(sender);
        return true;
    }

}
