package dev.matswuuu.beeswarm.command;

import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Component;

@Component
public class CommandUserConverter {

    @Autowired
    public void registerConverters(DefaultConversionService conversionService) {
        conversionService.addConverter(String.class, User.class, source ->
                Bukkit.getPlayerExact(source).getBungeePlayer());
        conversionService.addConverter(CommandSender.class, User.class, source ->
                source instanceof Player player ? player.getBungeePlayer() : null);
    }

}
