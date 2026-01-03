package dev.matswuuu.beeswarm.bee.command;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = "bee",
        permissions = "adm"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CreateBeeCommand {

    BeeService beeService;

    @CommandHandler
    public void execute(@Sender User gamePlayer, int amount, String type) {
        beeService.getBeeTypes().stream()
                .filter(v -> v.getName().equals(type))
                .findFirst()
                .ifPresent(beeType -> {
                    for (int i = 0; i < amount; i++) {
                        beeService.createBee(gamePlayer, beeType, i);
                    }
                });
    }

}
