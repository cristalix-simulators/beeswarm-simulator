package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.command.UserCommandHandler;
import org.matswuuu.invoice.booster.BoosterService;
import org.matswuuu.item.shopitem.sprinkler.SprinklerService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.placesprinkler")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class PlaceSprinklerCommandHandler implements UserCommandHandler {

    SprinklerService sprinklerService;

    @NonFinal
    CommandData command;

    @Override
    public boolean executeCommand(User sender, String[] args) {
        sprinklerService.place(sender);
        return true;
    }

}
