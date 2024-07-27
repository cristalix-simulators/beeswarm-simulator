package dev.matswuuu.beeswarm.command.admin;

import dev.matswuuu.beeswarm.hive.bee.ability.AbilityService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.completer.Completer;
import dev.matswuuu.sprukkit.library.command.annotations.validation.PlayerOnline;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.command.tabcompleter.impl.PlayerCompleterHandler;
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

@Command(
        aliases = "createabilitytoken",
        description = "beeswarm.command.create-ability-token.description",
        permissions = "beeswarm.admin"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CreateAbilityTokenCommand {

    AbilityService abilityService;

    @CommandHandler
    public void execute(@Completer(PlayerCompleterHandler.class) @PlayerOnline User target,
                        int beeIndex,
                        String abilityName) {
        var bee = target.getBees().get(beeIndex);
        var ability = bee.getAbilities().stream()
                .filter(a -> a.getName().equals(abilityName))
                .findFirst()
                .orElse(null);
        var location = target.getPlayer().getLocation();
        abilityService.createToken(bee, target, ability, location);
    }

}
