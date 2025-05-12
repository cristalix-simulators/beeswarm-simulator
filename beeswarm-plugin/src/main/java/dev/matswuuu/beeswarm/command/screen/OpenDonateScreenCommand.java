package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.game.cooldown.annotation.Cooldown;
import dev.matswuuu.wada.WadaAddons;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(
        aliases = "donate",
        description = "beeswarm.command.open-donate-screen.description"
)
@Component
public class OpenDonateScreenCommand {

    @Cooldown(value = 3, id = "donate-screen")
    @CommandHandler
    public void execute(@Sender Player sender) {
        var donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        donateMenu.open(sender);
    }

}
