package dev.matswuuu.beeswarm.command.other.hide;

import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "hide",
        description = "beeswarm.command.hide.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HidePlayersCommand {

    HideService hideService;

    @CommandHandler
    public void execute(@Sender Player sender, boolean state) {
        hideService.hide(sender, state);
        sender.sendMessage(new TranslatableComponent(state ?
                "beeswarm.playershiden" : "beeswarm.playersshown"));
    }

}
