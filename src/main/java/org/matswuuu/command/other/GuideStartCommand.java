package org.matswuuu.command.other;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.matswuuu.guide.GuideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.guidestart")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class GuideStartCommand implements CommandListener {

    GuideService guideService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(Player sender) {
        guideService.start(sender, 0);
        return true;
    }

}
