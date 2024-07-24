package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.item.shopitem.sprinkler.SprinklerManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Command(
        aliases = {"placesprinkler", "sprinkler"},
        description = "beeswarm.command.place-sprinkler.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlaceSprinklerCommand {

    SprinklerManager sprinklerManager;

    @Cooldown(value = 3, id = "place-sprinkler")
    @CommandHandler
    public void execute(@Sender User sender) {
        sprinklerManager.place(sender);
    }

}
