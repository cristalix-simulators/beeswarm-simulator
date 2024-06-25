package org.matswuuu.command;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.User;
import org.matswuuu.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

@Configuration
@SuppressWarnings("rawtypes")
public class AdditionalCommandConfiguration {

    @Autowired
    public void configureCommandArgsConverters(
            UserService userService,
            ItemService itemService,
            @Qualifier("commandArgsConverters") Map<Class<?>, BiFunction<Class, String, ?>> commandArgsConverters
    ) {
        commandArgsConverters.put(User.class, (_, u) -> userService.getUser(Bukkit.getPlayerExact(u)));
        commandArgsConverters.put(AbstractItem.class, (_, u) -> itemService.getItem(u));
    }

    @Autowired
    public void configureCommandSenderConverters(
            UserService userService,
            @Qualifier("commandSenderConverters") Map<Class<?>, Function<CommandSender, Object>> commandSenderConverters
    ) {
        commandSenderConverters.put(User.class, sender -> sender instanceof Player player ?
                userService.getUser(player) : null);
    }

}
