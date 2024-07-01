package org.matswuuu.command.other;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.annotation.CommandRequireValidPlayer;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import jakarta.annotation.PostConstruct;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.matswuuu.user.data.User;
import org.matswuuu.world.BeeSwarmWorld;
import org.matswuuu.world.BeeSwarmWorldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties("command.other.world")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class WorldCommand implements CommandListener {

    BeeSwarmWorldService beeSwarmWorldService;
    List<BeeSwarmWorld> worlds;

    @NonFinal
    CommandData command;

    @PostConstruct
    public void init() {
        var worldNameList = worlds.stream()
                .map(BeeSwarmWorld::getName)
                .toList();

        command.getArgs().add(worldNameList);
    }

    @CommandHandler
    public boolean execute(@CommandRequireValidPlayer User sender,
                           String worldName) {
        if (!beeSwarmWorldService.teleportToSpawn(sender, worldName)) {
            sender.getPlayer().sendMessage(
                    new TranslatableComponent("beeswarm.command.notenoughbees"));
        }

        return true;
    }

}
