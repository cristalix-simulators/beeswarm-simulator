package org.matswuuu.command.admin;

import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.hive.bee.ability.AbilityService;
import org.matswuuu.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.createabilitytoken")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class CreateAbilityTokenCommand implements CommandListener {

    AbilityService abilityService;

    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User target, int beeIndex, String abilityName) {
        var bee = target.getBees().get(beeIndex);
        var ability = bee.getAbilities().get(abilityName);

        abilityService.createToken(bee, target, ability, target.getPlayer().getLocation());

        return true;
    }

}
