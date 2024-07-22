package dev.matswuuu.beeswarm.command.other;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.BeeSwarmWorld;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.annotation.CommandRequireValidPlayer;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties("command.other.world")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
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
