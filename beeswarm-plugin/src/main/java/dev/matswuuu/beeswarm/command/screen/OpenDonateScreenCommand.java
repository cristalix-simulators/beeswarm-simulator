package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.invoice.InvoiceManager;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.Command;
import dev.matswuuu.sprukkit.library.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.library.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.game.cooldown.annotation.Cooldown;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Command(
        aliases = "donate",
        description = "beeswarm.command.open-donate-screen.description"
)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenDonateScreenCommand {

    InvoiceManager invoiceManager;

    @Cooldown(value = 3, id = "donate-screen")
    @CommandHandler
    public void execute(@Sender User sender,
                        @DefaultValue boolean loaded) {
        if (loaded) invoiceManager.openDonateScreen(sender);
        else invoiceManager.loadScreen(sender);
    }

}
