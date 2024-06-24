package org.matswuuu.command;

import dev.matswuuu.command.CommandService;
import org.bukkit.entity.Player;
import org.matswuuu.user.User;
import org.matswuuu.user.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommandConfiguration {

    @Bean
    public CommandService<User> userCommandService(UserService userService) {
        return new CommandService<>(sender ->
                sender instanceof Player player ? userService.getUser(player) : null);
    }

}
