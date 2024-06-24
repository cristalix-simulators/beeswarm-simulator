package org.matswuuu.command.other.hide;

import dev.matswuuu.command.CommandData;
import dev.matswuuu.command.handler.PlayerCommandHandler;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.matswuuu.command.UserCommandHandler;
import org.matswuuu.item.shopitem.sprinkler.SprinklerService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConfigurationProperties("command.other.hide")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class HidePlayersCommandHandler implements PlayerCommandHandler {

    HideService hideService;

    @NonFinal
    CommandData command;

    @Override
    public boolean executeCommand(Player sender, String[] args) {
        var state = hideService.hide(sender);
        sender.sendMessage(new TranslatableComponent(state ? "beeswarm.playershiden" : "beeswarm.playersshown"));

        return true;
    }

}
