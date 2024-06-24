package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import dev.matswuuu.command.handler.PlayerCommandHandler;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.matswuuu.command.UserCommandHandler;
import org.matswuuu.guide.GuideService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.guidestart")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class GuideStartCommandHandler implements PlayerCommandHandler {

    GuideService guideService;

    @NonFinal
    CommandData command;

    @Override
    public boolean executeCommand(Player sender, String[] args) {
        guideService.start(sender, 0);
        return true;
    }

}
