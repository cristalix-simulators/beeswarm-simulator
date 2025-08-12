package dev.matswuuu.beeswarm.realm.command;

import dev.matswuuu.beeswarm.realm.RealmSelectionMenu;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Command(
        aliases = "realm"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RealmSelectionMenuOpenCommand {

    RealmSelectionMenu realmSelectionMenu;

    @CommandHandler
    public void execute(@Sender User user) {
        realmSelectionMenu.open(user);
    }

}
