package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import dev.matswuuu.command.handler.PlayerCommandHandler;
import jakarta.annotation.PostConstruct;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.matswuuu.command.UserCommandHandler;
import org.matswuuu.user.User;
import org.matswuuu.world.WorldData;
import org.matswuuu.world.WorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties("command.other.world")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WorldCommandHandler implements UserCommandHandler {

    WorldService worldService;
    @Qualifier("worlds")
    List<WorldData> worlds;

    @Setter
    @NonFinal
    CommandData command;

    @PostConstruct
    public void init() {
        var worldNameList = worlds.stream()
                .map(WorldData::getWorldName)
                .toList();

        command.getArgs().add(worldNameList);
    }

    @Override
    public boolean executeCommand(User sender, String[] args) {
        if (!worldService.teleport(sender, args[0])) {
            sender.getPlayer().sendMessage(
                    new TranslatableComponent("beeswarm.command.notenoughbees"));
        }

        return true;
    }

}
