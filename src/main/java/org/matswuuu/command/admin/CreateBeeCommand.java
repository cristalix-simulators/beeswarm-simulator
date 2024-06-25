package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandEmptyValue;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.annotation.CommandRequiredRange;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.item.base.egg.EggService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@ConfigurationProperties("command.other.createbee")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CreateBeeCommand implements CommandListener {

    EggService eggService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User target,
                           String beeType,
                           @CommandEmptyValue @CommandRequiredRange(min = 0) long bond
    ) {
        var index = (int) target.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        eggService.hatch(beeType, target, index, bond);
        return true;
    }

}
