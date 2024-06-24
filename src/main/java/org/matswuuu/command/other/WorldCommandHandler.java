package org.matswuuu.command.other;

import dev.matswuuu.command.CommandData;
import dev.matswuuu.command.handler.PlayerCommandHandler;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.world")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class WorldCommandHandler implements PlayerCommandHandler {

    CommandData command;

    @Override
    public boolean executeCommand(Player sender, String[] args) {
        System.out.println(123);

        return true;
    }

}
