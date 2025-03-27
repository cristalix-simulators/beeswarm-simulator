package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.item.eqipable.sprinkler.SprinklerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"placesprinkler", "sprinkler"},
        description = "beeswarm.command.place-sprinkler.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlaceSprinklerCommand {

    SprinklerService sprinklerService;

    @Cooldown(value = 3, id = "place-sprinkler")
    @CommandHandler
    public void execute(@Sender User sender) {
        sprinklerService.place(sender);
    }

}
