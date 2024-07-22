package dev.matswuuu.beeswarm.command.other.hide;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.hide")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class HidePlayersCommand implements CommandListener {

    HideService hideService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(Player sender) {
        var state = hideService.hide(sender);
        sender.sendMessage(new TranslatableComponent(state ? "beeswarm.playershiden" : "beeswarm.playersshown"));

        return true;
    }

}
