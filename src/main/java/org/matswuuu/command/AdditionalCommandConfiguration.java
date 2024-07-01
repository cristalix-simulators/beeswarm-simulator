package org.matswuuu.command;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserService;
import org.matswuuu.user.test.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

@Configuration
@SuppressWarnings("rawtypes")
public class AdditionalCommandConfiguration {

    @Autowired
    public void configureCommandArgsConverters(
            UserDataService userDataService,
            ItemService itemService,
            Map<Class<?>, BiFunction<Class, String, ?>> commandArgsConverters
    ) {
        commandArgsConverters.put(User.class, (_, u) -> userDataService.getUser(Bukkit.getPlayerExact(u)));
        commandArgsConverters.put(AbstractItem.class, (_, u) -> itemService.getItem(u));
    }

    @Autowired
    public void configureCommandSenderConverters(
            UserDataService userDataService,
            Map<Class<?>, Function<CommandSender, Object>> commandSenderConverters
    ) {
        commandSenderConverters.put(User.class, sender ->
                sender instanceof Player player ? userDataService.getUser(player) : null);
    }

}
