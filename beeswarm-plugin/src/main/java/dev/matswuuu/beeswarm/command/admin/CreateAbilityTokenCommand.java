package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.command.CommandSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.createabilitytoken")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CreateAbilityTokenCommand implements CommandListener {

    AbilityService abilityService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(CommandSender sender, User target, int beeIndex, String abilityName) {
        if (target == null) {
            sender.sendMessage(new TranslatableComponent("beeswarm.command.playeroffline"));
            return true;
        }

        var bee = target.getBees().get(beeIndex);
        var ability = bee.getAbilities().get(abilityName);

        abilityService.createToken(bee, target, ability, target.getPlayer().getLocation());

        return true;
    }

}
