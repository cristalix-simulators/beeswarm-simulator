package dev.matswuuu.beeswarm.command;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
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
