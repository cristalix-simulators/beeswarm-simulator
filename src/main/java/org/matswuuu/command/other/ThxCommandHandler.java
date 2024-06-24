package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import jakarta.annotation.PostConstruct;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.matswuuu.command.UserCommandHandler;
import org.matswuuu.invoice.booster.BoosterService;
import org.matswuuu.user.User;
import org.matswuuu.world.WorldData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.thx")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ThxCommandHandler implements UserCommandHandler {

    BoosterService boosterService;

    @NonFinal
    CommandData command;

    @Override
    public boolean executeCommand(User sender, String[] args) {
        boosterService.thx(sender);
        return true;
    }

}
